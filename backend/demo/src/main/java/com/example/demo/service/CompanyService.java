package com.example.demo.service;

import com.example.demo.dto.ShareholderDTO;
import com.example.demo.entity.Company;
import com.example.demo.mapper.CompanyMapper;
import com.example.demo.mapper.StockHoldingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class CompanyService {

    private final CompanyMapper companyMapper;
    private final StockHoldingMapper stockHoldingMapper;
    private final StringRedisTemplate redisTemplate;

    public CompanyService(CompanyMapper companyMapper,
                          StockHoldingMapper stockHoldingMapper,
                          StringRedisTemplate redisTemplate) {
        this.companyMapper = companyMapper;
        this.stockHoldingMapper = stockHoldingMapper;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取所有公司
     */
    @Cacheable(value = "company", key = "'list'")
    public List<Company> getAll() {
        log.info(">>> Cache MISS, reading company list from MySQL");
        return companyMapper.selectList(null);
    }

    /**
     * 根据代码获取公司
     */
    @Cacheable(value = "company", key = "#code")
    public Company getByCode(String code) {
        log.info(">>> Cache MISS, reading company from MySQL: {}", code);
        Company exists = companyMapper.selectById(code);
        if (exists == null) {
            throw new RuntimeException("代码不存在: " + code);
        }
        return exists;
    }

    /**
     * 获取公司的股东列表
     */
    @Cacheable(value = "shareholders", key = "#companyCode")
    public List<ShareholderDTO> getShareholders(String companyCode) {
        log.info(">>> Cache MISS, reading shareholders from MySQL for company: {}", companyCode);
        return stockHoldingMapper.getShareholdersByCompany(companyCode);
    }

    /**
     * 新增公司
     */
    @CacheEvict(value = "company", key = "'list'")
    public void add(Company company) {
        Company exists = companyMapper.selectById(company.getCode());
        if (exists != null) {
            throw new RuntimeException("代码已存在: " + company.getCode());
        }
        companyMapper.insert(company);
        log.info(">>> Company added, cache cleared");
    }

    /**
     * 更新公司（同时清理相关股东的持仓缓存）
     */
    @Caching(evict = {
        @CacheEvict(value = "company", key = "'list'"),
        @CacheEvict(value = "company", key = "#company.code")
    })
    public void update(Company company) {
        Company exists = companyMapper.selectById(company.getCode());
        if (exists == null) {
            throw new RuntimeException("代码不存在: " + company.getCode());
        }
        
        // 1. 查出持有该公司的所有股东（用于清理缓存）
        List<Long> shareholderIds = stockHoldingMapper.getShareholderIdsByCompany(company.getCode());
        
        // 2. 更新公司信息
        exists.setName(company.getName());
        companyMapper.updateById(exists);
        
        // 3. 手动清理受影响股东的持仓组合缓存（因为 portfolio 里有公司名）
        for (Long id : shareholderIds) {
            redisTemplate.delete("hxredis:portfolio::" + id);
        }
        
        log.info(">>> Company updated, cleared {} shareholder portfolio caches", shareholderIds.size());
    }

    /**
     * 删除公司（级联删除持股记录 + 清理所有相关缓存）
     */
    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "company", key = "'list'"),
        @CacheEvict(value = "company", key = "#code"),
        @CacheEvict(value = "shareholders", key = "#code")
    })
    public void delete(String code) {
        Company exists = companyMapper.selectById(code);
        if (exists == null) {
            throw new RuntimeException("代码不存在: " + code);
        }

        // 1. 查出该公司的所有股东（用于清理缓存）
        List<Long> shareholderIds = stockHoldingMapper.getShareholderIdsByCompany(code);

        // 2. 删除持股关系
        int deleted = stockHoldingMapper.deleteByCompany(code);
        log.info(">>> 已删除公司 {} 的 {} 条持股记录", code, deleted);

        // 3. 删除公司
        companyMapper.deleteById(code);

        // 4. 手动清理受影响股东的持仓组合缓存（注解无法动态清理）
        for (Long id : shareholderIds) {
            redisTemplate.delete("hxredis:portfolio::" + id);
        }

        log.info(">>> Company {} deleted with cascade", code);
    }
}