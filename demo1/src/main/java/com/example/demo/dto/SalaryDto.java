package com.example.demo.dto;

import lombok.Data;

@Data
public class SalaryDto {
    private int id;
    private float workingAge;
    private float salaryAmount;
    private int industryId;
    private String industryName;

    public SalaryDto() {
    }

    public SalaryDto(int id,float workingAge ,float salaryAmount ) {
        this.id = id;
        this.workingAge = workingAge;
       this.salaryAmount = salaryAmount;
    }

    public SalaryDto(float workingAge ,float salaryAmount ) {
        this.workingAge = workingAge;
      this.salaryAmount = salaryAmount;
    }

    public SalaryDto(int id) {
        this.id = id;
    }

    public SalaryDto(int id, float workingAge, float salaryAmount, int industryId, String industryName) {
        this.id = id;
        this.workingAge = workingAge;
        this.salaryAmount = salaryAmount;
        this.industryId = industryId;
        this.industryName = industryName;
    }

    public SalaryDto(float workingAge, float salaryAmount, int industryId) {
        this.workingAge = workingAge;
        this.salaryAmount = salaryAmount;
        this.industryId = industryId;
    }

    public SalaryDto(int id, float workingAge, float salaryAmount, int industryId) {
        this.id = id;
        this.workingAge = workingAge;
        this.salaryAmount = salaryAmount;
        this.industryId = industryId;
    }
}
