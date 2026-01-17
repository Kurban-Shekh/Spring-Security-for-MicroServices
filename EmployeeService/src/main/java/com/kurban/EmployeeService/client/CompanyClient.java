package com.kurban.EmployeeService.client;

import com.kurban.EmployeeService.external.Company;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "CompanyService",
        fallback = CompanyFallback.class
)
public interface CompanyClient {
    @GetMapping("/company/{id}")
    public Company getCompanyById(@PathVariable Long id);
}
