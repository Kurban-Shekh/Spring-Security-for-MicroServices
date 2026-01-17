package com.kurban.CompanyService.impl;

import com.kurban.CompanyService.entity.Company;
import com.kurban.CompanyService.repository.CompanyRepository;
import com.kurban.CompanyService.service.CompanyService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyServiceImpl implements CompanyService {
    private final CompanyRepository companyRepository;

    public CompanyServiceImpl(CompanyRepository companyRepository){
        this.companyRepository = companyRepository;
    }

    @Override
    public List<Company> getAllCompany() {
        return companyRepository.findAll();
    }

    @Override
    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }

    @Override
    public Company saveCompany(Company company) {
        return companyRepository.save(company);
    }

    @Override
    public Optional<Company> updateCompany(Long id, Company company) {
        Optional<Company> companyOptional = companyRepository.findById(id);
        if(companyOptional.isEmpty()){
            return Optional.empty();
        }
        Company existingCompany = companyOptional.get();
        existingCompany.setCompanyName(company.getCompanyName());
        existingCompany.setCompanyLocation(company.getCompanyLocation());
        return Optional.of(companyRepository.save(existingCompany));
    }

    @Override
    public boolean deleteCompanyById(Long id) {
        if(companyRepository.existsById(id)){
            companyRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
