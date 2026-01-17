package com.kurban.Security.controller;

import com.kurban.Security.dto.LoginRequest;
import com.kurban.Security.dto.RegisterRequest;
import com.kurban.Security.dto.RoleRequest;
import com.kurban.Security.entity.Role;
import com.kurban.Security.exception.DuplicateRoleName;
import com.kurban.Security.exception.DuplicateUsernameException;
import com.kurban.Security.exception.InvalidLoginCredentials;
import com.kurban.Security.exception.InvalidRoleException;
import com.kurban.Security.service.AccountService;
import com.kurban.Security.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// This class will handle the singup and login as well as the admin privilege apis.
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AccountService accountService;
    private final RoleService roleService;

    public AuthController(AccountService accountService,RoleService roleService){
        this.accountService = accountService;
        this.roleService = roleService;
    }

    @PostMapping("/signup")
    public ResponseEntity<String> accountSignUp(@Valid @RequestBody RegisterRequest registerRequest) throws DuplicateUsernameException, InvalidRoleException {
        String token = accountService.accountSignup(registerRequest);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/login")
    public ResponseEntity<String> accountLogin(@Valid @RequestBody LoginRequest loginRequest) throws InvalidLoginCredentials {
        String token = accountService.accountLogin(loginRequest);
        return ResponseEntity.ok(token);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/add_role")
    public ResponseEntity<Role> addNewRole(@Valid @RequestBody RoleRequest roleRequest) throws DuplicateRoleName {
        return ResponseEntity.ok(roleService.createNewRole(roleRequest));
    }
}
