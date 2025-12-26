package com.example.demo.task;

import com.example.demo.service.ShareholderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务：缓存预热
 * 作用：定期清除并刷新缓存，保证缓存数据新鲜
 */
@Component
@EnableScheduling
@Slf4j
public class ShareholderSyncTask {

    private final ShareholderService shareholderService;

    public ShareholderSyncTask(ShareholderService shareholderService) {
        this.shareholderService = shareholderService;
    }

    /**
     * 缓存预热/刷新任务
     * 每 10 分钟执行一次，先清除缓存再重新加载
     */
    @Scheduled(fixedRate = 600_000)
    @CacheEvict(value = "shareholder", key = "'list'")
    public void syncDataToRedis() {
        log.info(">>> 开始执行 Shareholder Redis 缓存预热任务...");
        try {
            // 调用 getAll() 会触发 @Cacheable 重新写入缓存
            shareholderService.getAll();
            log.info(">>> 股东列表缓存预热完成");
        } catch (Exception e) {
            log.error(">>> 股东缓存预热失败", e);
        }
    }
}
