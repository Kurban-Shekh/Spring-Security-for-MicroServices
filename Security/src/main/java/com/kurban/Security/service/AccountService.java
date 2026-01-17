package com.kurban.Security.service;

import com.kurban.Security.dto.LoginRequest;
import com.kurban.Security.dto.RegisterRequest;
import com.kurban.Security.entity.Account;
import com.kurban.Security.entity.Role;
import com.kurban.Security.exception.DuplicateUsernameException;
import com.kurban.Security.exception.InvalidLoginCredentials;
import com.kurban.Security.exception.InvalidRoleException;
import com.kurban.Security.repository.AccountRepository;
import com.kurban.Security.security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public AccountService(AccountRepository accountRepository,RoleService roleService,PasswordEncoder passwordEncoder,JwtUtils jwtUtils, AuthenticationManager authenticationManager) {
        this.accountRepository = accountRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
    }

    public String accountSignup(RegisterRequest registerRequest) throws DuplicateUsernameException, InvalidRoleException {
        if(accountRepository.existsByUsername(registerRequest.username())){
            throw new DuplicateUsernameException();
        }

        Account account = new Account();
        account.setUsername(registerRequest.username());
        account.setPassword(passwordEncoder.encode(registerRequest.password()));

        HashSet<Role> accountRoles = new HashSet<>();

        if(registerRequest.roles() != null && !registerRequest.roles().isEmpty()){
            for(String roleString: registerRequest.roles()){
                String roleName = roleString.startsWith("ROLE_")?roleString:"ROLE_"+roleString;
                Optional<Role> roleOptional = roleService.findByRolename(roleName);
                if(roleOptional.isEmpty()){
                    throw new InvalidRoleException();
                }
                accountRoles.add(roleOptional.get());
            }
        }else{
            Optional<Role> defaultRole = roleService.findByRolename("ROLE_USER");
            if(defaultRole.isEmpty()){
                throw new InvalidRoleException();
            }
            accountRoles.add(defaultRole.get());
        }

        account.setRoles(accountRoles);
        accountRepository.save(account);

        return jwtUtils.generateToken(account.getUsername(),account.getRoles());
    }

    public String accountLogin(LoginRequest loginRequest) throws InvalidLoginCredentials {
        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.username(),
                            loginRequest.password()
                    )
            );
            Account account = accountRepository.findByUsername(loginRequest.username()).orElseThrow(()->new UsernameNotFoundException("username not found"));
            return jwtUtils.generateToken(account.getUsername(),account.getRoles());
        } catch (Exception e) {
            throw new InvalidLoginCredentials();
        }
    }
}
