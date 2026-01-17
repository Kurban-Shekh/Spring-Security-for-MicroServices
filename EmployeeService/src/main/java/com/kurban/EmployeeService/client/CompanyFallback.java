package com.kurban.EmployeeService.client;

import com.kurban.EmployeeService.external.Company;
import org.springframework.stereotype.Component;

@Component
public class CompanyFallback implements CompanyClient{
    @Override
    public Company getCompanyById(Long id) {
        return null;
    }
}
