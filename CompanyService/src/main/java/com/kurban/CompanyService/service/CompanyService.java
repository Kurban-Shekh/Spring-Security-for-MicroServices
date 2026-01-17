package com.kurban.CompanyService.service;

import com.kurban.CompanyService.entity.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyService {
    List<Company> getAllCompany();
    Optional<Company> getCompanyById(Long id);
    Company saveCompany(Company company);
    Optional<Company> updateCompany(Long id, Company company);
    boolean deleteCompanyById(Long id);
}
