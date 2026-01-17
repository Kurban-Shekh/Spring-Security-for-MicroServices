package com.kurban.EmployeeService.external;

public class Company {
    private Long id;
    private String companyName;
    private String companyLocation;

    public Company() {
    }

    public Company(Long id, String companyName, String companyLocation) {
        this.id = id;
        this.companyName = companyName;
        this.companyLocation = companyLocation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyLocation() {
        return companyLocation;
    }

    public void setCompanyLocation(String companyLocation) {
        this.companyLocation = companyLocation;
    }
}
