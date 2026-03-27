package com.septeo.ulyses.technical.test.infra;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Logs directly to file system.
 * Thread safe.
 *
 **/
public class Logger {

    private static final String LOG_FILE = "logs/requests.log";
    private static final String LOG_DIR = "logs";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final ReentrantLock lock = new ReentrantLock();
    private static BufferedWriter writer;

    private static void initialize() {
        if (writer != null) {
            return;
        }
        try {
            File dir = new File(LOG_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            writer = new BufferedWriter(new FileWriter(LOG_FILE, true));
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    public static void writeLog(String httpMethod, String url, int statusCode, long processingTimeMs) {
        lock.lock();
        try {
            initialize();
            if (writer == null) {
                return;
            }
            String timestamp = LocalDateTime.now().format(FORMATTER);
            String logEntry = String.format("%s | %s | %s | %d | %dms%n",
                timestamp, httpMethod, url, statusCode, processingTimeMs);
            writer.write(logEntry);
            writer.flush();
        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    public static void close() {
        lock.lock();
        try {
            if (writer != null) {
                writer.close();
                writer = null;
            }
        } catch (IOException e) {
            System.err.println("Failed to close logger: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
}
