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

    // Here we are intercepting the request and authenticating the jwt token so that we can set the security context, if no token is found, then no privilege will be granted.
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
