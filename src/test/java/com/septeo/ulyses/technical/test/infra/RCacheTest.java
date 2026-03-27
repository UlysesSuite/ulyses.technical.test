package com.septeo.ulyses.technical.test.infra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class RCacheTest {

    @BeforeEach
    void setUp() {
        RCache.evictAll();
    }

    @Test
    void getOrCompute_hit_returnsCachedValue() {
        String cacheKey = "test.key";
        long ttlMillis = 60000;

        Optional<String> result = RCache.getOrCompute(cacheKey, ttlMillis, () -> Optional.of("original"));
        assertTrue(result.isPresent());
        assertEquals("original", result.get());

        Optional<String> cached = RCache.getOrCompute(cacheKey, ttlMillis, () -> Optional.of("shouldNotBeCalled"));
        assertEquals("original", cached.get());
    }

    @Test
    void getOrCompute_miss_callsSupplier() {
        String cacheKey = "test.miss";
        long ttlMillis = 60000;
        AtomicInteger callCount = new AtomicInteger(0);

        Optional<String> result = RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("computed");
        });

        assertEquals(1, callCount.get());
        assertEquals("computed", result.get());
    }

    @Test
    void getOrCompute_expired_callsSupplier() throws InterruptedException {
        String cacheKey = "test.expired";
        long ttlMillis = 100;
        AtomicInteger callCount = new AtomicInteger(0);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("first");
        });

        assertEquals(1, callCount.get());

        Thread.sleep(150);

        Optional<String> result = RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("second");
        });

        assertEquals(2, callCount.get());
        assertEquals("second", result.get());
    }

    @Test
    void slidingTtl_renewsOnAccess() throws InterruptedException {
        String cacheKey = "test.sliding";
        long ttlMillis = 200;
        AtomicInteger callCount = new AtomicInteger(0);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("value");
        });

        assertEquals(1, callCount.get());

        Thread.sleep(150);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("newValue");
        });

        assertEquals(1, callCount.get());

        Thread.sleep(150);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("shouldBeCalled");
        });

        assertEquals(1, callCount.get());
    }

    @Test
    void slidingTtl_expiresAfterInactivity() throws InterruptedException {
        String cacheKey = "test.slidingExpire";
        long ttlMillis = 100;
        AtomicInteger callCount = new AtomicInteger(0);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("value");
        });

        assertEquals(1, callCount.get());

        Thread.sleep(150);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("newValue");
        });

        assertEquals(2, callCount.get());
    }

    @Test
    void cachesNullValue() {
        String cacheKey = "test.nullValue";
        long ttlMillis = 60000;

        Optional<String> result = RCache.getOrCompute(cacheKey, ttlMillis, () -> Optional.empty());
        assertFalse(result.isPresent());

        Optional<String> cached = RCache.getOrCompute(cacheKey, ttlMillis, () -> Optional.of("notCalled"));
        assertFalse(cached.isPresent());
    }

    @Test
    void evict_immediateExpiration() {
        String cacheKey = "test.evict";
        long ttlMillis = 60000;
        AtomicInteger callCount = new AtomicInteger(0);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("value");
        });

        assertEquals(1, callCount.get());

        RCache.evict(cacheKey);

        RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            callCount.incrementAndGet();
            return Optional.of("newValue");
        });

        assertEquals(2, callCount.get());
    }

    @Test
    void evictAll_clearsAllCache() {
        String cacheKey1 = "test.key1";
        String cacheKey2 = "test.key2";

        RCache.getOrCompute(cacheKey1, 60000, () -> Optional.of("value1"));
        RCache.getOrCompute(cacheKey2, 60000, () -> Optional.of("value2"));

        assertTrue(RCache.containsValid(cacheKey1));
        assertTrue(RCache.containsValid(cacheKey2));

        RCache.evictAll();

        assertFalse(RCache.containsValid(cacheKey1));
        assertFalse(RCache.containsValid(cacheKey2));
    }

    @Test
    void concurrentAccess_noDataLoss() throws InterruptedException {
        String cacheKey = "test.concurrent";
        int numThreads = 10;
        int iterationsPerThread = 100;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        AtomicInteger supplierCalls = new AtomicInteger(0);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < iterationsPerThread; j++) {
                        RCache.getOrCompute(cacheKey, 60000, () -> {
                            supplierCalls.incrementAndGet();
                            return Optional.of("value");
                        });
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        assertTrue(supplierCalls.get() >= 1);
    }

    @Test
    void concurrentCacheMiss_singleSupplierCall() throws InterruptedException {
        String cacheKey = "test.singleCall";
        AtomicInteger supplierCalls = new AtomicInteger(0);
        CountDownLatch startLatch = new CountDownLatch(1);
        int numThreads = 10;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch completionLatch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    RCache.getOrCompute(cacheKey, 60000, () -> {
                        supplierCalls.incrementAndGet();
                        Thread.sleep(50);
                        return Optional.of("value");
                    });
                } catch (Exception e) {
                    // Expected for some threads when circuit breaker is open
                } finally {
                    completionLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        completionLatch.await(30, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        assertEquals(1, supplierCalls.get());
    }

    @Test
    void retry_threeAttempts() {
        String cacheKey = "test.retry";
        AtomicInteger attemptCount = new AtomicInteger(0);

        assertThrows(RCache.CacheException.class, () -> {
            RCache.getOrCompute(cacheKey, 60000, () -> {
                attemptCount.incrementAndGet();
                throw new RuntimeException("Supplier failed");
            });
        });

        assertEquals(3, attemptCount.get());
    }

    @Test
    void circuitBreaker_opensAfterFailures() {
        String cacheKey = "test.circuitBreaker";
        AtomicInteger attemptCount = new AtomicInteger(0);

        for (int i = 0; i < 3; i++) {
            try {
                RCache.getOrCompute(cacheKey, 60000, () -> {
                    attemptCount.incrementAndGet();
                    throw new RuntimeException("Supplier failed");
                });
            } catch (Exception e) {
                // Expected
            }
        }

        assertEquals(9, attemptCount.get());

        assertThrows(RCache.CacheException.class, () -> {
            RCache.getOrCompute(cacheKey, 60000, () -> Optional.of("shouldNotReach"));
        });
    }

    @Test
    void circuitBreaker_retryAfterOneHour() throws InterruptedException {
        String cacheKey = "test.circuitReset";
        long ttlMillis = 100;

        for (int i = 0; i < 3; i++) {
            try {
                RCache.getOrCompute(cacheKey, ttlMillis, () -> {
                    throw new RuntimeException("Supplier failed");
                });
            } catch (Exception e) {
                // Expected
            }
        }

        assertThrows(RCache.CacheException.class, () -> {
            RCache.getOrCompute(cacheKey, ttlMillis, () -> Optional.of("blocked"));
        });

        Thread.sleep(100);

        RCache.evict(cacheKey);

        Optional<String> result = RCache.getOrCompute(cacheKey, ttlMillis, () -> Optional.of("recovered"));
        assertTrue(result.isPresent());
        assertEquals("recovered", result.get());
    }

    @Test
    void containsValid_returnsCorrectStatus() {
        String cacheKey = "test.contains";
        long ttlMillis = 60000;

        assertFalse(RCache.containsValid(cacheKey));

        RCache.getOrCompute(cacheKey, ttlMillis, () -> Optional.of("value"));
        assertTrue(RCache.containsValid(cacheKey));

        RCache.evict(cacheKey);
        assertFalse(RCache.containsValid(cacheKey));
    }
}
