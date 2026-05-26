package com.example.demo.entity;
import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name="salary")
public class Salary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private float workingAge;
    private float salaryAmount;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.REFRESH}, optional = false)
    @JoinColumn(name = "industry_id")
    private Industry industry;

    public Salary() {
    }

    public Salary(int id, float workingAge, float salaryAmount) {
        this.id = id;
        this.workingAge = workingAge;
        this.salaryAmount = salaryAmount;
    }

    public Salary(float workingAge, float salaryAmount) {
        this.workingAge = workingAge;
        this.salaryAmount = salaryAmount;
    }

    public Salary(int id, Industry industry, float salaryAmount, float workingAge) {
        this.id = id;
        this.industry = industry;
        this.salaryAmount = salaryAmount;
        this.workingAge = workingAge;
    }
}
