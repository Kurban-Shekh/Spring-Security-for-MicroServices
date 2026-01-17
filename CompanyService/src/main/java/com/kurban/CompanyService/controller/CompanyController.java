package com.kurban.CompanyService.controller;

import com.kurban.CompanyService.entity.Company;
import com.kurban.CompanyService.service.CompanyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/company")
public class CompanyController {
    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<Company>> getAllCompany(){
        List<Company> companies = companyService.getAllCompany();
        if(companies.isEmpty()){
            return ResponseEntity.noContent().build();
        }else{
            return ResponseEntity.ok(companies);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Company> getCompanyById(@PathVariable Long id){
        Optional<Company> company = companyService.getCompanyById(id);
        if(company.isEmpty()){
            return ResponseEntity.notFound().build();
        }else{
            return ResponseEntity.ok(company.get());
        }
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<Company> createCompany(@RequestBody Company company){
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.saveCompany(company));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Company> updateCompany(@PathVariable Long id, @RequestBody Company company){
        Optional<Company> companyOptional = companyService.updateCompany(id, company);
        if(companyOptional.isEmpty()){
            return ResponseEntity.notFound().build();
        }else{
            return ResponseEntity.ok(companyOptional.get());
        }
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCompanyById(@PathVariable Long id){
        if(companyService.deleteCompanyById(id)){
            return ResponseEntity.ok("The company has been deleted from our database");
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("The company is not present in our database.");
        }
    }
}
