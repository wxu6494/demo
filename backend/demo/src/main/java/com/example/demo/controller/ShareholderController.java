package com.example.demo.controller;

import com.example.demo.dto.ShareholderPortfolioDTO;
import com.example.demo.entity.Shareholder;
import com.example.demo.service.ShareholderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shareholder")
@CrossOrigin(origins = "http://localhost:5173")
public class ShareholderController {

    private final ShareholderService shareholderService;

    public ShareholderController(ShareholderService shareholderService) {
        this.shareholderService = shareholderService;
    }

    // 获取所有股东列表
    @GetMapping
    public ResponseEntity<List<Shareholder>> list() {
        return ResponseEntity.ok(shareholderService.getAll());
    }

    // 根据ID获取单个股东
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(shareholderService.getById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 添加股东
    @PostMapping
    public ResponseEntity<?> add(@RequestBody Shareholder shareholder) {
        shareholderService.add(shareholder);
        return ResponseEntity.status(HttpStatus.CREATED).body(shareholder);
    }

    // 更新股东信息
    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Shareholder shareholder) {
        try {
            shareholder.setId(id);
            shareholderService.update(shareholder);
            return ResponseEntity.ok("修改成功");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 删除股东
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        try {
            shareholderService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 获取股东持仓
    @GetMapping("/{id}/portfolio")
    public ResponseEntity<List<ShareholderPortfolioDTO>> getPortfolio(@PathVariable Long id) {
        return ResponseEntity.ok(shareholderService.getPortfolio(id));
    }
}
