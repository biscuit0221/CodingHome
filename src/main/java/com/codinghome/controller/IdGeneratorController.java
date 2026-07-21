package com.codinghome.controller;

import com.codinghome.common.Result;
import com.codinghome.id.CustomSnowflakeIdGenerator;
import com.codinghome.id.CustomSnowflakeIdGenerator.IdInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 雪花算法演示接口（阶段 1）。
 *
 * <p>提供 ID 生成、解析、批量生成等调试接口，方便演示与测试。</p>
 */
@RestController
@RequestMapping("/api/id")
@RequiredArgsConstructor
public class IdGeneratorController {

    private final CustomSnowflakeIdGenerator idGenerator;

    /** 生成单个 ID */
    @GetMapping("/generate")
    public Result<Long> generate() {
        return Result.success(idGenerator.nextId());
    }

    /** 批量生成 ID（演示用） */
    @GetMapping("/batch")
    public Result<Long> batch(Integer count) {
        if (count == null || count <= 0 || count > 10000) {
            count = 10;
        }
        long first = idGenerator.nextId();
        for (int i = 1; i < count; i++) {
            idGenerator.nextId();
        }
        return Result.success(first);
    }

    /** 解析 ID 各部分信息 */
    @GetMapping("/parse")
    public Result<IdInfo> parse(Long id) {
        if (id == null) {
            return Result.fail(400, "id 不能为空");
        }
        return Result.success(idGenerator.parseId(id));
    }
}