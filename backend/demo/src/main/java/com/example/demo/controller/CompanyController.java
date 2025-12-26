package com.example.demo.controller;

import com.example.demo.dto.ShareholderDTO;
import com.example.demo.entity.Company;
import com.example.demo.service.CompanyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/company")
@CrossOrigin(origins = "http://localhost:5173")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // 获取所有公司
    @GetMapping
    public ResponseEntity<List<Company>> list() {
        return ResponseEntity.ok(companyService.getAll());
    }

    // 根据代码获取公司
    @GetMapping("/{code}")
    public ResponseEntity<?> getByCode(@PathVariable String code) {
        try {
            return ResponseEntity.ok(companyService.getByCode(code));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 新增公司
    @PostMapping
    public ResponseEntity<?> add(@RequestBody Company company) {
        try {
            companyService.add(company);
            return ResponseEntity.status(HttpStatus.CREATED).body(company);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // 更新公司
    @PutMapping("/{code}")
    public ResponseEntity<String> update(@PathVariable String code, @RequestBody Company company) {
        try {
            company.setCode(code);
            companyService.update(company);
            return ResponseEntity.ok("修改成功");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 删除公司
    @DeleteMapping("/{code}")
    public ResponseEntity<String> delete(@PathVariable String code) {
        try {
            companyService.delete(code);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 获取公司的股东列表
    @GetMapping("/{code}/shareholders")
    public ResponseEntity<List<ShareholderDTO>> getCompanyShareholders(@PathVariable String code) {
        return ResponseEntity.ok(companyService.getShareholders(code));
    }
}