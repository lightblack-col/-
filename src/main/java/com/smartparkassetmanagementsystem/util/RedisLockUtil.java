package com.smartparkassetmanagementsystem.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * Redis分布式锁工具类
 */
@Slf4j
@Component
public class RedisLockUtil {

    private final StringRedisTemplate redisTemplate;

    public RedisLockUtil(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 尝试获取锁
     * @param key 锁的key
     * @param value 锁的值（通常是请求标识）
     * @param timeout 超时时间（秒）
     * @return 是否获取成功
     */
    public boolean tryLock(String key, String value, long timeout) {
        try {
            Boolean result = redisTemplate.opsForValue()
                    .setIfAbsent(key, value, timeout, TimeUnit.SECONDS);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("获取锁失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 释放锁
     * @param key 锁的key
     * @param value 锁的值
     * @return 是否释放成功
     */
    public boolean releaseLock(String key, String value) {
        try {
            String script = "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                    "return redis.call('del', KEYS[1]) else return 0 end";
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(script);
            redisScript.setResultType(Long.class);
            Long result = redisTemplate.execute(
                    redisScript,
                    Collections.singletonList(key),
                    value
            );
            return result != null && result > 0;
        } catch (Exception e) {
            log.error("释放锁失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 生成锁的key
     */
    public String generateLockKey(String prefix, Object... params) {
        StringBuilder key = new StringBuilder(prefix);
        for (Object param : params) {
            key.append(":").append(param);
        }
        return key.toString();
    }
}

