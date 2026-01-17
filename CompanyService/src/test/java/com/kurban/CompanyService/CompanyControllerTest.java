package com.kurban.CompanyService;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kurban.CompanyService.controller.CompanyController;
import com.kurban.CompanyService.entity.Company;
import com.kurban.CompanyService.service.CompanyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CompanyControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CompanyService companyService;

    @InjectMocks
    private CompanyController companyController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String USERNAME = "admin";
    private static final String ROLES = "ROLE_ADMIN";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(companyController)
                .build();
    }

    @Test
    void getAllCompany_shouldReturn200_whenCompaniesExist() throws Exception {
        Company company = new Company();
        company.setId(1L);
        company.setCompanyName("TestCompany");

        when(companyService.getAllCompany()).thenReturn(List.of(company));

        mockMvc.perform(get("/company/all")
                        .header("USERNAME", USERNAME)
                        .header("ROLES", ROLES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].companyName").value("TestCompany"));
    }

    @Test
    void getAllCompany_shouldReturn204_whenEmpty() throws Exception {
        when(companyService.getAllCompany()).thenReturn(List.of());

        mockMvc.perform(get("/company/all")
                        .header("USERNAME", USERNAME)
                        .header("ROLES", ROLES))
                .andExpect(status().isNoContent());
    }

    @Test
    void getCompanyById_shouldReturn404_whenNotFound() throws Exception {
        when(companyService.getCompanyById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/company/1")
                        .header("USERNAME", USERNAME)
                        .header("ROLES", ROLES))
                .andExpect(status().isNotFound());
    }

    @Test
    void createCompany_shouldReturn201() throws Exception {
        Company company = new Company();
        company.setId(1L);
        company.setCompanyName("NewCompany");

        when(companyService.saveCompany(any())).thenReturn(company);

        mockMvc.perform(post("/company")
                        .header("USERNAME", USERNAME)
                        .header("ROLES", ROLES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(company)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyName").value("NewCompany"));
    }

    @Test
    void deleteCompany_shouldReturn404_whenNotFound() throws Exception {
        when(companyService.deleteCompanyById(1L)).thenReturn(false);

        mockMvc.perform(delete("/company/1")
                        .header("USERNAME", USERNAME)
                        .header("ROLES", ROLES))
                .andExpect(status().isNotFound());
    }
}
