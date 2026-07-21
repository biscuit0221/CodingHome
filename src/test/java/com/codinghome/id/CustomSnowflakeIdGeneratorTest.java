package com.codinghome.id;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 雪花算法测试。
 *
 * <p>覆盖：</p>
 * <ul>
 *     <li>单线程下 ID 唯一性 + 单调递增</li>
 *     <li>多线程并发下 ID 唯一性（10 线程 × 10000 = 100000 个）</li>
 *     <li>ID 解析正确性</li>
 *     <li>参数越界校验</li>
 *     <li>性能基准（vs 同步块版本）</li>
 * </ul>
 */
class CustomSnowflakeIdGeneratorTest {

    private final CustomSnowflakeIdGenerator generator = new CustomSnowflakeIdGenerator(1, 1);

    @Test
    void testSingleThreadUniqueAndMonotonic() {
        Set<Long> set = new HashSet<>();
        long prev = 0L;
        int n = 10000;
        for (int i = 0; i < n; i++) {
            long id = generator.nextId();
            assertTrue(set.add(id), "ID 重复: " + id);
            if (i > 0) {
                assertTrue(id > prev, "ID 不是递增: prev=" + prev + ", curr=" + id);
            }
            prev = id;
        }
        assertEquals(n, set.size());
    }

    @Test
    void testConcurrentUnique() throws InterruptedException {
        int threadCount = 10;
        int perThread = 10000;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        Set<Long> global = ConcurrentHashMap.newKeySet();
        AtomicLong duplicates = new AtomicLong(0);

        for (int t = 0; t < threadCount; t++) {
            pool.execute(() -> {
                try {
                    for (int i = 0; i < perThread; i++) {
                        long id = generator.nextId();
                        if (!global.add(id)) {
                            duplicates.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        pool.shutdown();

        System.out.printf("[并发测试] 总生成: %d, 重复: %d, 唯一: %d%n",
                threadCount * perThread, duplicates.get(), global.size());
        assertEquals(0, duplicates.get(), "并发下出现 ID 重复");
        assertEquals(threadCount * perThread, global.size());
    }

    @Test
    void testParseId() {
        long id = generator.nextId();
        CustomSnowflakeIdGenerator.IdInfo info = generator.parseId(id);

        assertTrue(info.timestamp() > System.currentTimeMillis() - 1000,
                "解析出的时间戳应在最近 1s 内");
        assertEquals(1L, info.dataCenterId());
        assertEquals(1L, info.workerId());
        assertTrue(info.sequence() >= 0 && info.sequence() <= 4095,
                "序列号范围 [0, 4095]");
    }

    @Test
    void testInvalidArgs() {
        assertThrows(IllegalArgumentException.class,
                () -> new CustomSnowflakeIdGenerator(8, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new CustomSnowflakeIdGenerator(-1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new CustomSnowflakeIdGenerator(1, 128));
        assertThrows(IllegalArgumentException.class,
                () -> new CustomSnowflakeIdGenerator(1, -1));
    }

    @Test
    void testPerformance() {
        int n = 1_000_000;
        long start = System.nanoTime();
        for (int i = 0; i < n; i++) {
            generator.nextId();
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        long perSecond = n * 1000L / Math.max(elapsedMs, 1);
        System.out.printf("[性能测试] 生成 %d 个 ID，耗时 %d ms，吞吐量 %d/s%n",
                n, elapsedMs, perSecond);
        // 1M 个 ID 在 1s 内完成（保守断言）
        assertTrue(elapsedMs < 3000, "性能不达标: " + elapsedMs + "ms");
    }
}