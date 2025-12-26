package com.example.demo.task;

import com.example.demo.service.CompanyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 公司列表缓存预热任务
 * 定期清除并刷新公司列表缓存，保持前端访问的高可用与低延迟。
 */
@Slf4j
@Component
@EnableScheduling
public class CompanySyncTask {

    private final CompanyService companyService;

    public CompanySyncTask(CompanyService companyService) {
        this.companyService = companyService;
    }

    /**
     * 每 10 分钟刷新一次公司列表缓存
     */
    @Scheduled(fixedRate = 600_000)
    @CacheEvict(value = "company", key = "'list'")
    public void syncCompanyListToRedis() {
        log.info(">>> 开始执行 Company Redis 缓存预热任务...");
        try {
            // 调用 getAll() 会触发 @Cacheable 重新写入缓存
            companyService.getAll();
            log.info(">>> 公司列表缓存预热完成");
        } catch (Exception e) {
            log.error(">>> 公司缓存预热失败", e);
        }
    }
}
