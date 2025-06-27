package com.septeo.ulyses.technical.test.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class LoggingFilter implements Filter {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String LOG_DIR = "logs";
    private static final String LOG_FILE = "api.log";

    private final File logFile;

    public LoggingFilter() {
        File logDir = new File(LOG_DIR);
        if (!logDir.exists()) {
            boolean created = logDir.mkdirs();
            if (!created) {
                System.err.println("No se pudo crear el directorio de logs: " + LOG_DIR);
            }
        }
        logFile = new File(logDir, LOG_FILE);
        if (!logFile.exists()) {
            try {
                boolean created = logFile.createNewFile();
                if (!created) {
                    System.err.println("No se pudo crear el archivo de log: " + logFile.getAbsolutePath());
                }
            } catch (IOException e) {
                System.err.println("Error creando el archivo de log: " + e.getMessage());
            }
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        LocalDateTime start = LocalDateTime.now();
        long startTime = System.currentTimeMillis();

        chain.doFilter(request, response);

        long duration = System.currentTimeMillis() - startTime;
        String logLine = String.format("%s | %s | %s | %d | %d ms%n",
                start.format(formatter),
                req.getMethod(),
                req.getRequestURI(),
                res.getStatus(),
                duration);

        if (!logFile.getParentFile().exists()) {
            boolean created = logFile.getParentFile().mkdirs();
            if (!created) {
                System.err.println("No se pudo crear el directorio de logs justo antes de escribir.");
            }
        }

        try (FileWriter fw = new FileWriter(logFile, true)) {
            fw.write(logLine);
        } catch (IOException e) {
            System.err.println("Error al escribir en el archivo de log: " + e.getMessage());
        }
    }
}