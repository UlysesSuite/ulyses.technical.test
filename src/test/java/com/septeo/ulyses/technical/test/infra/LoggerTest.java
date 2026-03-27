package com.septeo.ulyses.technical.test.infra;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LoggerTest {

    private static final String LOG_FILE = "logs/requests.log";

    @BeforeEach
    void setUp() {
        Logger.close();
        File dir = new File("logs");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File logFile = new File(LOG_FILE);
        if (logFile.exists()) {
            logFile.delete();
        }
    }

    @AfterEach
    void tearDown() {
        Logger.close();
    }

    @Test
    void writeLog_concurrentWrites_allWritesAreRecorded() throws InterruptedException, IOException {
        int numThreads = 10;
        int writesPerThread = 100;
        int expectedTotalWrites = numThreads * writesPerThread;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        AtomicInteger successfulWrites = new AtomicInteger(0);

        for (int i = 0; i < numThreads; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < writesPerThread; j++) {
                        Logger.writeLog("GET", "/api/test", 200, threadNum + j);
                        successfulWrites.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        assertEquals(expectedTotalWrites, successfulWrites.get());

        List<String> lines = Files.readAllLines(Paths.get(LOG_FILE));
        assertEquals(expectedTotalWrites, lines.size());

        for (String line : lines) {
            assertTrue(line.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} \\| GET \\| /api/test \\| 200 \\| \\d+ms"));
        }
    }

    @Test
    void writeLog_noConcurrentAccess_noDataLoss() throws InterruptedException, IOException {
        int numThreads = 5;
        int writesPerThread = 50;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < writesPerThread; j++) {
                        Logger.writeLog("POST", "/api/brands", 201, j);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        List<String> lines = Files.readAllLines(Paths.get(LOG_FILE));
        int expectedLines = numThreads * writesPerThread;

        assertEquals(expectedLines, lines.size());
    }

    @Test
    void writeLog_differentMethods_allLoggedCorrectly() throws InterruptedException, IOException {
        String[] methods = {"GET", "POST", "PUT", "DELETE"};
        int numThreads = methods.length;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            final String method = methods[i];
            executor.submit(() -> {
                try {
                    for (int j = 0; j < 20; j++) {
                        Logger.writeLog(method, "/api/test", 200, j);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        List<String> lines = Files.readAllLines(Paths.get(LOG_FILE));

        for (String method : methods) {
            long count = lines.stream()
                .filter(line -> line.contains("| " + method + " |"))
                .count();
            assertEquals(20, count, "Method " + method + " should have 20 entries");
        }
    }
}
