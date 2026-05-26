package com.example.demo.service.impl;

import com.example.demo.dto.IndustryDto;
import com.example.demo.dto.SalaryDto;
import com.example.demo.entity.Industry;
import com.example.demo.entity.Salary;
import com.example.demo.repository.IndustryRepository;
import com.example.demo.repository.SalaryRepository;
import com.example.demo.service.SalaryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.persistence.EntityNotFoundException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SalaryServiceImpl implements SalaryService {
    @Resource
    SalaryRepository salaryRepository;

    @Resource
    IndustryRepository industryRepository;

    private final RestTemplate restTemplate =new RestTemplate();

    @Override
    public List<SalaryDto> findAll() {
        return salaryRepository.findAllSalaryDto();
    }

    @Override
    public List<SalaryDto> findByWorkingAge(float workingAge) {
        return salaryRepository.findSalaryDtoByWorkingAge(workingAge);
    }

    @Override
    public void add(SalaryDto entity) {
        Salary salary=new Salary(entity.getWorkingAge(),entity.getSalaryAmount());
        IndustryDto industryDto=industryRepository.
                findIndustryDtoById(entity.getIndustryId());
        Industry industry = new Industry(
                industryDto.getId(), industryDto.getName());
        salary.setIndustry(industry);
        salaryRepository.save(salary);
    }

    @Override
    public void update(SalaryDto entity) {
        Salary salary=find(entity.getId());
        salary.setWorkingAge(entity.getWorkingAge());
        salary.setSalaryAmount(entity.getSalaryAmount());
        IndustryDto industryDto=industryRepository.
                findIndustryDtoById(entity.getIndustryId());
        Industry industry = new Industry(
                industryDto.getId(), industryDto.getName());
        salary.setIndustry(industry);
        salaryRepository.save(salary);
    }

    @Override
    public void delete(SalaryDto entity) {
        Salary salary=find(entity.getId());
        salaryRepository.delete(salary);
    }

    @Override
    public SalaryDto findById(int id) {
        return salaryRepository.findSalaryDtoById(id);
    }

    @Override
    public float predict(float workingAge) {
        String baseUrl="http://127.0.0.1:5000/SalaryLinearRegressionPredict";
        ObjectMapper mapper = new ObjectMapper();
        String requestJson = "";
        try{
            requestJson = mapper.writeValueAsString(
                    Collections.singletonMap("workingAge", workingAge)
            );
        }catch (Exception e){
            throw new RuntimeException("JSON序列化失败:"+ e.getMessage());
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(requestJson, headers);

        try{
            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );
            String jsonResponse = response.getBody();
            JsonNode rootNode = mapper.readTree(jsonResponse);
            String result = rootNode.get("result").toString();
            System.out.println("从Python获取的运行结果:" + result);
            return Float.parseFloat(result);
        }catch(Exception e){
            throw new RuntimeException("调用Flask服务失败" + e.getMessage());
        }

    }

    @Override
    public float predictByPoly(String industryType, float workingAge) {
        String baseUrl="http://127.0.0.1:5000/SalaryPolynomialFeaturesPredict";
        ObjectMapper mapper = new ObjectMapper();
        String requestJson = "";
        try{
            Map<String, Object> params = new HashMap<>();
            params.put("industryType", industryType);
            params.put("workingAge", workingAge);
            requestJson = mapper.writeValueAsString(params);
        }catch (Exception e){
            throw new RuntimeException("JSON序列化失败:"+ e.getMessage());
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(requestJson, headers);

        try{
            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );
            String jsonResponse = response.getBody();
            JsonNode rootNode = mapper.readTree(jsonResponse);
            String result = rootNode.get("result").toString();
            System.out.println("从Python获取的运行结果:" + result);
            return Float.parseFloat(result);
        }catch(Exception e){
            throw new RuntimeException("调用Flask服务失败" + e.getMessage());
        }
    }

    @Override
    public List<String> getSalaryStatisticsCategories() {
        List<String> categories = new ArrayList<>();
        List<IndustryDto> industryDtos = industryRepository.findAllIndustryDto();

        for(IndustryDto industryDto : industryDtos)
        {
            String industryName = industryDto.getName();
            categories.add(industryName);
        }
        return categories;
    }

    public Map<Integer, List<SalaryDto>> getSalaryGroupBy(){
        List<SalaryDto> salaryList = findAll();

        return salaryList.stream()
                .collect(Collectors.groupingBy(
                        SalaryDto::getIndustryId,
                        Collectors.toList()
                ));
    }

    @Override
    public List<Integer> getSalaryStatisticsValues() {
        List<Integer> values = new ArrayList<>();
        Map<Integer, List<SalaryDto>> salaryList = getSalaryGroupBy();

        for(Map.Entry<Integer, List<SalaryDto>> entry : salaryList.entrySet()){
            List<SalaryDto> salaryDtos = entry.getValue();
            int value = salaryDtos.size();
            values.add(value);
        }

        return values;
    }


    public Salary find(int id){
        Optional<Salary> optionalSalary = salaryRepository.findById(id);
        Salary salary= optionalSalary.orElseThrow(
                () -> new EntityNotFoundException(
                        "编号" + id + "对应的Salary类未找到"
                )
        );
        return salary;
    }
}
