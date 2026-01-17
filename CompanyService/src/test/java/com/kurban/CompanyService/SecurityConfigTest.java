package com.kurban.CompanyService;

import com.kurban.CompanyService.security.JwtAuthenticationFilter;
import com.kurban.CompanyService.security.SecurityConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class SecurityConfigTest {

    @Test
    void jwtAuthenticationFilterBeanMethodShouldReturnInstance() {
        SecurityConfig securityConfig = new SecurityConfig();

        JwtAuthenticationFilter filter = securityConfig.jwtAuthenticationFilter();

        assertNotNull(filter);
    }
}
