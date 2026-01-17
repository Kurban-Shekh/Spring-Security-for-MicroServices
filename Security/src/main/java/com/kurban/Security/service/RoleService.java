package com.kurban.Security.service;

import com.kurban.Security.dto.RoleRequest;
import com.kurban.Security.entity.Role;
import com.kurban.Security.exception.DuplicateRoleName;
import com.kurban.Security.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RoleService {
    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Optional<Role> findByRolename(String role){
        return roleRepository.findByName(role);
    }

    public Role createNewRole(RoleRequest roleRequest) throws DuplicateRoleName {
        String roleName = roleRequest.roleName();
        String name = roleName.startsWith("ROLE_") ? roleName : "ROLE_"+roleName.toUpperCase();

        if(roleRepository.existsByName(name)){
            throw new DuplicateRoleName();
        }

        Role role = new Role();
        role.setName(name);
        return roleRepository.save(role);
    }
}
