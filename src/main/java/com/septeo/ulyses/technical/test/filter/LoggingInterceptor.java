package com.septeo.ulyses.technical.test.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
public class LoggingInterceptor extends OncePerRequestFilter {

    private static final DateTimeFormatter TS_LINE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter TS_NAME =
            DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm_ss");
    private static final Pattern FILE_REGEX =
            Pattern.compile("log_\\d{4}_\\d{2}_\\d{2}_\\d{2}_\\d{2}_\\d{2}\\.log");

    private final Path logDir;
    private final int  maxLines;

    private volatile Path           activeFile;
    private volatile BufferedWriter writer;
    private final AtomicInteger     lineCount = new AtomicInteger();
    private final Object            lock      = new Object();

    public LoggingInterceptor(@Value("${app.log.dir:logs}") String dir,
                              @Value("${app.log.max-lines:250000}") int maxLines) {

        this.logDir   = Paths.get(dir.trim());
        this.maxLines = maxLines;
        createOrOpenFile();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest  request,
                                    HttpServletResponse res,
                                    FilterChain          chain)
            throws ServletException, IOException {

        Instant start = Instant.now();
        StatusCapture w = new StatusCapture(res);

        try { chain.doFilter(request, w); }
        finally {
            int status = w.status == HttpServletResponse.SC_OK ? res.getStatus() : w.status;
            long ms    = Duration.between(start, Instant.now()).toMillis();
            String line = String.format("[%s] %s %s - %d - %dms%n",
                    TS_LINE.format(LocalDateTime.ofInstant(start, ZoneId.systemDefault())),
                    request.getMethod(), request.getRequestURL(), status, ms);

            if      (status >= 500) line.trim();
            else if (status >= 400) line.trim();
            else                    line.trim();

            writeLine(line);
        }
    }

    private static final class StatusCapture extends HttpServletResponseWrapper {
        private int status = SC_OK;
        StatusCapture(HttpServletResponse r){ super(r);}
        public void setStatus(int s){ super.setStatus(s); status=s; }
        public void sendError(int s) throws IOException { super.sendError(s); status=s; }
        public void sendError(int s,String m) throws IOException{ super.sendError(s,m); status=s; }
    }

    private void createOrOpenFile() {
        try {
            Files.createDirectories(logDir);
            Path newest = Files.list(logDir)
                    .filter(p -> FILE_REGEX.matcher(p.getFileName().toString()).matches())
                    .max(Comparator.naturalOrder())
                    .orElse(null);

            if (newest != null && Files.isRegularFile(newest)) {
                long lines = Files.lines(newest).count();
                if (lines < maxLines) {           // reuse
                    activeFile = newest;
                    writer = Files.newBufferedWriter(activeFile,
                            StandardCharsets.UTF_8,
                            StandardOpenOption.APPEND);
                    lineCount.set((int) lines);
                    log.info("Re-using request log {} ({} lines)", newest.getFileName(), lines);
                    return;
                }
            }
            startNewFile();
        } catch (IOException e) {
            throw new IllegalStateException("Log initialisation failed in " + logDir, e);
        }
    }

    private void startNewFile() throws IOException {
        String name = "log_" + TS_NAME.format(LocalDateTime.now()) + ".log";
        activeFile  = logDir.resolve(name);
        writer = Files.newBufferedWriter(activeFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.APPEND);
        lineCount.set(0);
        log.info("Opened new request log {}", activeFile.getFileName());
    }

    private void writeLine(String txt) {
        synchronized (lock) {
            try {
                if (lineCount.incrementAndGet() > maxLines) {
                    writer.close();
                    startNewFile();
                    lineCount.set(1);
                }
                writer.write(txt);
                writer.flush();
            } catch (IOException io) {
                System.err.print(txt);
                log.error("Failed to write request log", io);
            }
        }
    }
}
