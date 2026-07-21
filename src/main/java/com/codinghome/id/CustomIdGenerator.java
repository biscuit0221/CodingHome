package com.codinghome.id;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * MyBatis-Plus 集成：把自定义雪花算法注入到 ID 生成流程。
 *
 * <p>只要 Entity 上用 {@code @TableId(type = IdType.ASSIGN_ID)}，
 * MyBatis-Plus 就会调用此实现类的 nextId() 来生成主键。</p>
 */
@Component
@RequiredArgsConstructor
public class CustomIdGenerator implements IdentifierGenerator {

    private final CustomSnowflakeIdGenerator idGenerator;

    @Override
    public Long nextId(Object entity) {
        return idGenerator.nextId();
    }
}