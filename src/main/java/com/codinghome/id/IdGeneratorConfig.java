package com.codinghome.id;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 雪花算法配置。
 *
 * <p>workerId 与 dataCenterId 的获取策略：</p>
 * <ol>
 *     <li>优先从配置文件中读取（application.yml 的 codinghome.id.*）</li>
 *     <li>如果未配置，自动用本机 IP 哈希计算（开发环境默认）</li>
 * </ol>
 *
 * <p>生产环境建议接入分布式协调服务（Redis SETNX / ZK）统一分配。</p>
 */
@Slf4j
@Configuration
public class IdGeneratorConfig {

    @Value("${codinghome.id.data-center-id:#{null}}")
    private Long configuredDataCenterId;

    @Value("${codinghome.id.worker-id:#{null}}")
    private Long configuredWorkerId;

    @Bean
    public CustomSnowflakeIdGenerator idGenerator() {
        long dataCenterId;
        long workerId;

        if (configuredDataCenterId != null && configuredWorkerId != null) {
            dataCenterId = configuredDataCenterId;
            workerId = configuredWorkerId;
            log.info("使用配置的雪花算法节点：dataCenterId={}, workerId={}", dataCenterId, workerId);
        } else {
            // 自动用本机 IP 哈希（dev 友好，每次启动稳定）
            String ip = LocalIpUtils.getLocalIp();
            dataCenterId = (Math.abs(ip.hashCode()) % 8);
            workerId = (Math.abs((ip + "-" + System.getProperty("user.name")).hashCode()) % 128);
            log.info("自动生成雪花算法节点（基于 IP={}）：dataCenterId={}, workerId={}",
                    ip, dataCenterId, workerId);
        }

        return new CustomSnowflakeIdGenerator(dataCenterId, workerId);
    }
}