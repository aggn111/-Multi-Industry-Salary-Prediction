package com.example.demo.repository;


import com.example.demo.dto.SalaryDto;
import com.example.demo.entity.Salary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SalaryRepository extends JpaRepository<Salary,Integer> {
    @Query("SELECT new com.example.demo.dto.SalaryDto(" +
            "s.id, s.workingAge, s.salaryAmount, " +
            "i.id as industryId, i.name as industryName) " +
            "FROM Salary s join s.industry i")
    List<SalaryDto> findAllSalaryDto();


    @Query("SELECT new com.example.demo.dto.SalaryDto(" +
            "s.id, s.workingAge, s.salaryAmount, " +
            "i.id as industryId, i.name as industryName) " +
            "FROM Salary s join s.industry i " +
            "WHERE s.id=:id")
    SalaryDto findSalaryDtoById(@Param("id") int id);

    @Query("SELECT new com.example.demo.dto.SalaryDto(" +
            "s.id, s.workingAge, s.salaryAmount, " +
            "i.id as industryId, i.name as industryName) " +
            "FROM Salary s join s.industry i " +
             "WHERE ABS(s.workingAge - :workingAge) < 0.0001")
    List<SalaryDto> findSalaryDtoByWorkingAge(@Param("workingAge") float workingAge);


}
