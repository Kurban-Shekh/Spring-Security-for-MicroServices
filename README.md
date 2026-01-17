# Securing Microservices Using Spring Security and JWT token

## High-level architecture
Here we have designed a microservice architecture with Company and Employee services registered via Eureka. 

The entry point is an API Gateway which handles routing and security enforcement. Authentication and user management is isolated into a Security microservice that issues JWT tokens.

For /auth/** requests, the gateway routes directly to the security service. For all other endpoints, the gateway validates JWT tokens and enriches the request with user identity and role information so downstream services don’t need to validate tokens again. 

Each service has a lightweight filter that reads those headers, populates the `SecurityContextHolder`, and then we apply method-level authorization using Spring Security annotations. To prevent header forgery, internal services are not exposed publicly and only accept traffic from the gateway.

# Security Microservice

The Security microservice is responsible for authentication and authorization management in the system. It handles user registration (signup), login, and role-based access control by issuing JWT tokens after successful authentication. It also provides admin-level APIs to manage users, roles, and permissions.

This service is exposed only through the API Gateway, so external clients cannot call it directly. The gateway forwards /auth/** requests to the security service, and for all other requests it validates JWT tokens before routing them to downstream microservices.

Now Let's look at the different sections of this microservice

### UserDetails
Your application stores user information in your own domain/entity class (like `Account`). But Spring Security doesn’t directly understand your custom model, it expects a `UserDetails` object.

So `UserPrincipal` acts as an adapter/wrapper around `Account`, Its main purpose is to convert your database user model (`Account`) into a Spring Security–compatible user object (`UserDetails`), so Spring Security can work with it during login and authorization.

```java
package com.kurban.Security.security;

import com.kurban.Security.entity.Account;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

public class UserPrincipal implements UserDetails {
    private final Account account;

    public UserPrincipal(Account account){
        this.account = account;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return account.getRoles()
                .stream()
                .map(role-> (GrantedAuthority)role::getName)
                .collect(Collectors.toList());
    }

    @Override
    public @Nullable String getPassword() {
        return this.account.getPassword();
    }

    @Override
    public String getUsername() {
        return this.account.getUsername();
    }
}
```

### UserDetailsService

Spring Security uses the `UserDetailsService` interface as the standard contract to load user data.
Whenever a user tries to log in, Spring Security calls `loadUserByUsername(username)`

So the below class is basically your custom user lookup service, This `AccountDetailsService` class is the bridge between Spring Security and your database inside the Security Microservice. Its main responsibility is to load user information from the DB during authentication and return it in a format Spring Security understands (`UserDetails`).

```java
package com.kurban.Security.service;

import com.kurban.Security.entity.Account;
import com.kurban.Security.repository.AccountRepository;
import com.kurban.Security.security.UserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountDetailsService implements UserDetailsService {
    private final AccountRepository accountRepository;

    public AccountDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(()->new UsernameNotFoundException("Invalid username"));
        return new UserPrincipal(account);
    }
}
```

### JwtUtils

This `JwtUtils` class is the core JWT utility component inside your Security Microservice. Its main responsibility is to create JWT tokens after successful login and later parse/validate tokens so the system can trust the user identity and roles coming in future requests.

In short:
- Login time → generate token
- Request time → extract username/roles + validate token

```java
package com.kurban.Security.security;

import java.security.Key;
import java.util.*;

import com.kurban.Security.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

@Component
public class JwtUtils {
    private final Key secretkey;
    private final Long expirationMS;

    public JwtUtils(){
        this.secretkey = Keys.hmacShaKeyFor("mysupersecurejwtsecretkeywithatleast32bytes".getBytes());
        this.expirationMS = 900000L;
    }

    public String generateToken(String username, Set<Role> roles){
        HashMap<String,Object> claims = new HashMap<>();
        claims.put("roles",new ArrayList<>(roles));

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime()+this.expirationMS))
                .signWith(this.secretkey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token){
        return extractClaims(token).getSubject();
    }

    public boolean isValidToken(String token){
        Claims claims = extractClaims(token);
        try{
            return claims.getExpiration().after(new Date());
        }catch (Exception e){
            return false;
        }
    }

    public List<String> extractRoles(String token) {
        Claims claims = extractClaims(token);
        Object rolesObj = claims.get("roles");

        if (!(rolesObj instanceof List<?> rolesList)) {
            return List.of();
        }

        return rolesList.stream()
                .filter(role -> role instanceof Map<?, ?>)
                .map(role -> (Map<?, ?>) role)
                .map(roleMap -> String.valueOf(roleMap.get("name")))
                .toList();
    }

    private Claims extractClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(this.secretkey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
```

### JwtAuthenticationFilter

This `JwtAuthenticationFilter` is the JWT-based authentication filter in your Security Microservice. Its job is to intercept every incoming HTTP request, check whether a JWT token is present and valid, and if yes, build an authenticated user context inside Spring Security (`SecurityContextHolder`).

If a token is missing or invalid, the request continues as an unauthenticated request, meaning protected endpoints will be rejected later by Spring Security authorization rules.

Here `SecurityContextHolder` is used to tell the spring security who the user is and what authorizations do they have .

```java
package com.kurban.Security.security;

import com.kurban.Security.service.AccountDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final AccountDetailsService accountDetailsService;

    public JwtAuthenticationFilter(JwtUtils jwtUtils, AccountDetailsService accountDetailsService) {
        this.jwtUtils = jwtUtils;
        this.accountDetailsService = accountDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        String token = null;

        if(StringUtils.hasText(header) && header.startsWith("Bearer ")){
            token = header.substring(7);
        }

        if(token!= null && jwtUtils.isValidToken(token) && SecurityContextHolder.getContext().getAuthentication() == null){
            String username = jwtUtils.extractUsername(token);
            UserDetails account = accountDetailsService.loadUserByUsername(username);

            var authObject = new UsernamePasswordAuthenticationToken(
                    account,
                    null,
                    account.getAuthorities()
            );

            authObject.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authObject);

        }

        filterChain.doFilter(request,response);
    }
}
```

### SecurityConfig

`SecurityConfig` is the central configuration class that defines how Spring Security will protect your Security microservice.

It controls:
- which endpoints are public vs protected
- how authentication is performed (JWT + DB user lookup)
- whether sessions are used or not
- what filter chain will run for every request

Here annotation `@EnableMethodSecurity` enables annotations like `@PreAuthorize("hasRole('ADMIN')")` and `@PreAuthorize("hasAuthority('USER')")`.

```java
package com.kurban.Security.security;

import com.kurban.Security.service.AccountDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtUtils jwtUtils;
    private final AccountDetailsService accountDetailsService;

    public SecurityConfig(JwtUtils jwtUtils, AccountDetailsService accountDetailsService) {
        this.jwtUtils = jwtUtils;
        this.accountDetailsService = accountDetailsService;
    }

    @Bean
    public JwtAuthenticationFilter getJwtAuthenticationFilter(){
        return new JwtAuthenticationFilter(jwtUtils,accountDetailsService);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity){
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests( auth-> auth
                        .requestMatchers("/auth/**").permitAll()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(getJwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accountDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration){
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
```

The above code looks like a lot, so just break it down and try to understand what each part is doing here:

1. <strong> JwtAuthenticationFilter Bean </strong>
    ``` java
    @Bean
    public JwtAuthenticationFilter getJwtAuthenticationFilter(){
        return new JwtAuthenticationFilter(jwtUtils,accountDetailsService);
    }
    ```
    This registers your custom filter as a Spring bean.

    What it does at runtime
    - This filter runs on each request and:
    - extracts Bearer token from Authorization header
    validates token using JwtUtils
    - loads user using AccountDetailsService
    - sets SecurityContextHolder with authenticated user.

2. <strong> AuthenticationProvider </strong>

```java
@Bean
public AuthenticationProvider authenticationProvider(){
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accountDetailsService);
    provider.setPasswordEncoder(passwordEncoder());
    return provider;
}
```
An `AuthenticationProvider` is the component that performs the core authentication logic.

When someone logs in with username/password, Spring Security creates an authentication request object and asks the provider:

“Is this user valid? If yes, return an authenticated object.”

We are using `DaoAuthenticationProvider` which is a built-in Spring Security provider for:

    - username/password authentication
    - with users loaded from DB via UserDetailsService

When your login request is processed (usually through an AuthenticationManager call):

- `DaoAuthenticationProvider` calls your `AccountDetailsService.loadUserByUsername(username)`
- It gets back your `UserPrincipal (UserDetails)`
- It extracts the stored hashed password from DB using getPassword()
- It uses the configured PasswordEncoder to verify password from request, matches with hashed password in DB
- If correct → it returns an authenticated object with roles (GrantedAuthorities)
- Then your login API typically generates JWT using those roles

So this provider is the DB + password verification engine.

3. <strong>AuthenticationManager </strong>

```java
@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration){
    return configuration.getAuthenticationManager();
}
```
It is the top-level component Spring Security uses to perform authentication, think of it as the coordinator.

It receives the login authentication request and delegates it to the correct AuthenticationProvider.

<strong> What happens behind the scenes </strong>

When you do something like this (in your login controller/service):

```java
    authenticationManager.authenticate(
    new UsernamePasswordAuthenticationToken(username, password)
    );
```

Spring Security:

- accepts that token as an authentication request
- asks available providers: “Can you authenticate this type?”
- DaoAuthenticationProvider handles it because it supports username/password
- it returns authenticated user details (or throws exception)

That’s why you expose an AuthenticationManager bean — so your login endpoint can authenticate users cleanly using Spring’s internal pipeline.


# API GATEWAY

The API Gateway is the single entry point for all client requests in the system. Instead of exposing each microservice directly, we route everything through the gateway so we can centralize cross-cutting concerns like routing, authentication, and request validation.

In our architecture, the gateway performs two main responsibilities:

## 1. Routing / Load balancing

1. It routes requests to the correct microservice based on the URL pattern (for example /company/** → Company Service, /employee/** → Employee Service).

2. Since services are registered in Eureka, the gateway can dynamically discover service instances rather than relying on hardcoded host/ports.

## 2. Centralized JWT Security

1. Requests going to /auth/** are forwarded directly to the Security microservice (login/signup endpoints are public).

2. For all other requests, the gateway checks the Authorization header, validates the JWT token, and then enriches the request by adding headers like username and roles.

3. This way, downstream microservices don’t need to validate JWT again — they just read the forwarded headers and populate SecurityContextHolder for method-level authorization.

So overall, the API Gateway acts as a routing layer + security enforcement layer, keeping microservices focused only on business logic.

### SecurityConfig for API GATEWAY

```java
package com.kurban.APIGateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;


@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/auth/**").permitAll()
                        .anyExchange().permitAll()
                )
                .build();
    }
}
```
Here we can observe that there are few but subtle changes as compared to the `SecurityConfig` of the microservices which are :
1. Here we have used `@EnableWebFluxSecurity`,this is important because Spring Cloud Gateway is built on Spring WebFlux, meaning:
    - requests are handled in a non-blocking reactive pipeline
    - filters are WebFilter style, not servlet filters

    So the gateway security configuration must be `SecurityWebFilterChain`, not `SecurityFilterChain` (Servlet).

2. Anothere thing that you will observe from the `SecurityConfig` is that **Why is everything permitted here?**

    This design typically means the gateway is NOT using Spring Security as the main enforcement mechanism.

    Instead, you are enforcing auth using a custom gateway filter (`JwtAuthenticationFilter` show below) and that filter will validate JWT and enrich requests

    So the gateway security is intentionally permissive because the actual authorization decision is happening in the filter logic, not inside Spring Security rules.

### JwtAuthenticationFilter for API GATEWAY

This `JwtAuthenticationFilter` in the API Gateway is the central authentication enforcement layer for your entire microservice system. Since all client traffic comes through the gateway, this filter ensures that only requests with a valid JWT token can reach protected services, and it also enriches the request with user identity and roles so downstream microservices don’t need to validate JWT again.

```java
package com.kurban.APIGateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.apache.http.HttpHeaders;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtils jwtUtils;

    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        // Skip authentication for auth endpoints
        if (request.getURI().getPath().startsWith("/auth")) {
            return chain.filter(exchange);
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        String token = header.substring(7);

        try {
            // Parse token ONCE
            Claims claims = jwtUtils.extractClaims(token);

            String username = claims.getSubject();
            List<String> roles = jwtUtils.extractRoles(token);

            ServerHttpRequest newRequest = request.mutate()
                    .header("USERNAME", username)
                    .header("ROLES", String.join(" ", roles))
                    .build();

            return chain.filter(exchange.mutate().request(newRequest).build());

        } catch (ExpiredJwtException ex) {
            return unauthorized(exchange);

        } catch (JwtException ex) {
            return unauthorized(exchange);
        }
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        // Run early in the filter chain
        return -1;
    }
}
```

Here we have implemented `GlobalFilter` and `Ordered` instead of `OncePerRequestFilter` unlike other spring boot microservices why we have done that is because:

1. `GlobalFilter`

    This means it runs for every route/request passing through Spring Cloud Gateway.

    This is exactly what you want because JWT validation is a cross-cutting concern and should not be repeated in each route config.

2. `Ordered`

    Allows you to control filter execution priority.
    You return -1, so it runs early and rejects bad requests before routing happens.

3. Also here we are using `Mono<void>` instead of `void` because gateway is WebFlux-based, so:
    - you don’t block threads
    - you return Mono<Void> representing async completion

    This filter must be non-blocking and lightweight.


# Microservice's Security Modules

### JwtAuthenticationFilter for microservices

This `JwtAuthenticationFilter` inside the Microservices is the microservice-level security filter that completes the security flow started at the API Gateway.

Unlike the gateway filter (which validates the JWT), this filter does not validate the token again. Instead, it trusts the gateway and uses the forwarded identity headers to establish the authenticated user in Spring Security for the current request.

```java
package com.kurban.CompanyService.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException{
        String username = request.getHeader("USERNAME");
        String roles = request.getHeader("ROLES");

        if (username == null || roles == null) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "User context missing"
            );
            return;
        }

        List<SimpleGrantedAuthority> authorities =
                Arrays.stream(roles.split(" "))
                        .map(SimpleGrantedAuthority::new)
                        .toList();

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                username,
                null,
                authorities
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request,response);
    }
}

```
