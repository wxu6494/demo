package com.example.demo.service;

import com.example.demo.dto.ShareholderPortfolioDTO;
import com.example.demo.entity.Shareholder;
import com.example.demo.mapper.ShareholderMapper;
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
public class ShareholderService {

    private final ShareholderMapper shareholderMapper;
    private final StockHoldingMapper stockHoldingMapper;
    private final StringRedisTemplate redisTemplate;

    public ShareholderService(ShareholderMapper shareholderMapper,
                              StockHoldingMapper stockHoldingMapper,
                              StringRedisTemplate redisTemplate) {
        this.shareholderMapper = shareholderMapper;
        this.stockHoldingMapper = stockHoldingMapper;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取所有股东
     */
    @Cacheable(value = "shareholder", key = "'list'")
    public List<Shareholder> getAll() {
        log.info(">>> Cache MISS, reading shareholder list from MySQL");
        return shareholderMapper.selectList(null);
    }

    /**
     * 根据ID获取股东
     */
    @Cacheable(value = "shareholder", key = "#id")
    public Shareholder getById(Long id) {
        log.info(">>> Cache MISS, reading shareholder from MySQL: {}", id);
        Shareholder exists = shareholderMapper.selectById(id);
        if (exists == null) {
            throw new RuntimeException("Shareholder not found: " + id);
        }
        return exists;
    }

    /**
     * 获取股东的持股组合
     */
    @Cacheable(value = "portfolio", key = "#shareholderId")
    public List<ShareholderPortfolioDTO> getPortfolio(Long shareholderId) {
        log.info(">>> Cache MISS, reading portfolio from MySQL for shareholder: {}", shareholderId);
        return stockHoldingMapper.getPortfolioByShareholder(shareholderId);
    }

    /**
     * 新增股东
     */
    @CacheEvict(value = "shareholder", key = "'list'")
    public void add(Shareholder shareholder) {
        shareholderMapper.insert(shareholder);
        log.info(">>> Shareholder added, cache cleared");
    }

    /**
     * 更新股东（同时清理相关公司的股东列表缓存）
     */
    @Caching(evict = {
        @CacheEvict(value = "shareholder", key = "'list'"),
        @CacheEvict(value = "shareholder", key = "#shareholder.id")
    })
    public void update(Shareholder shareholder) {
        Shareholder exists = shareholderMapper.selectById(shareholder.getId());
        if (exists == null) {
            throw new RuntimeException("Shareholder not found: " + shareholder.getId());
        }
        
        // 1. 查出该股东持有的所有公司（用于清理缓存）
        List<String> companyCodes = stockHoldingMapper.getCompanyCodesByShareholder(shareholder.getId());
        
        // 2. 更新股东信息
        exists.setName(shareholder.getName());
        shareholderMapper.updateById(exists);
        
        // 3. 手动清理受影响公司的股东列表缓存
        for (String code : companyCodes) {
            redisTemplate.delete("hxredis:shareholders::" + code);
        }
        
        log.info(">>> Shareholder updated, cleared {} company shareholder caches", companyCodes.size());
    }

    /**
     * 删除股东（级联删除持股记录 + 清理所有相关缓存）
     */
    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "shareholder", key = "'list'"),
        @CacheEvict(value = "shareholder", key = "#id"),
        @CacheEvict(value = "portfolio", key = "#id")
    })
    public void delete(Long id) {
        Shareholder exists = shareholderMapper.selectById(id);
        if (exists == null) {
            throw new RuntimeException("Shareholder not found: " + id);
        }

        // 1. 查出该股东持有的所有公司
        List<String> companyCodes = stockHoldingMapper.getCompanyCodesByShareholder(id);

        // 2. 删除持股关系
        int deleted = stockHoldingMapper.deleteByShareholder(id);
        log.info(">>> 已删除股东 {} 的 {} 条持股记录", id, deleted);

        // 3. 删除股东
        shareholderMapper.deleteById(id);

        // 4. 手动清理受影响公司的股东列表缓存
        for (String code : companyCodes) {
            redisTemplate.delete("hxredis:shareholders::" + code);
        }

        log.info(">>> Shareholder {} deleted with cascade", id);
    }
}
