package com.cogent.twitter.infrastructure.excel;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Manages Excel file paths, per-file locks, and workbook lifecycle.
 *
 * Design note: Each repository holds a dedicated lock object obtained from
 * this manager, keeping concurrent writes to different files independent
 * while preventing data corruption within the same file.
 *
 * The load-modify-save pattern is intentionally simple for MVP readability.
 * Swapping to a RDBMS later only requires new repository implementations —
 * domain interfaces remain unchanged (Open/Closed Principle).
 */
@Slf4j
@Component
public class ExcelWorkbookManager {

    @Value("${app.excel.data-dir}")
    private String dataDir;

    // One coarse-grained lock per file is enough for this MVP
    private final Object usersLock     = new Object();
    private final Object tweetsLock    = new Object();
    private final Object followersLock = new Object();

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(dataDir));
        log.info("Excel data directory ready: {}", Paths.get(dataDir).toAbsolutePath());
    }

    // -------------------------------------------------------------------------
    // Path helpers
    // -------------------------------------------------------------------------

    public Path getUsersPath()     { return Paths.get(dataDir, "users.xlsx"); }
    public Path getTweetsPath()    { return Paths.get(dataDir, "tweets.xlsx"); }
    public Path getFollowersPath() { return Paths.get(dataDir, "followers.xlsx"); }

    // -------------------------------------------------------------------------
    // Lock helpers
    // -------------------------------------------------------------------------

    public Object getUsersLock()     { return usersLock; }
    public Object getTweetsLock()    { return tweetsLock; }
    public Object getFollowersLock() { return followersLock; }

    // -------------------------------------------------------------------------
    // Workbook lifecycle
    // -------------------------------------------------------------------------

    /**
     * Load workbook from disk, or create a fresh one with the given header row
     * if the file does not yet exist.
     */
    public Workbook loadOrCreate(Path path, String sheetName, String[] headers) throws IOException {
        if (Files.exists(path)) {
            try (InputStream is = Files.newInputStream(path)) {
                return new XSSFWorkbook(is);
            }
        }

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet(sheetName);
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        save(wb, path);
        log.info("Initialised Excel file: {}", path.getFileName());
        return wb;
    }

    /** Flush workbook contents back to disk. */
    public void save(Workbook wb, Path path) throws IOException {
        try (OutputStream os = Files.newOutputStream(path)) {
            wb.write(os);
        }
    }
}