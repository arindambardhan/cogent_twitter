package com.cogent.twitter.infrastructure.excel;

import com.cogent.twitter.domain.model.Role;
import com.cogent.twitter.domain.model.User;
import com.cogent.twitter.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Excel-backed implementation of {@link UserRepository}.
 *
 * Sheet layout (users.xlsx / "Users"):
 *  0  id
 *  1  username
 *  2  email
 *  3  phone
 *  4  display_name
 *  5  password_hash
 *  6  role
 *  7  date_of_birth   (ISO-8601 date string)
 *  8  bio
 *  9  created_at      (ISO-8601 datetime string)
 *  10 is_active
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class ExcelUserRepository implements UserRepository {

    private static final String   SHEET_NAME = "Users";
    private static final String[] HEADERS    = {
            "id", "username", "email", "phone", "display_name",
            "password_hash", "role", "date_of_birth", "bio", "created_at", "is_active"
    };

    // Column index constants — avoids magic numbers
    private static final int COL_ID           = 0;
    private static final int COL_USERNAME      = 1;
    private static final int COL_EMAIL         = 2;
    private static final int COL_PHONE         = 3;
    private static final int COL_DISPLAY_NAME  = 4;
    private static final int COL_PASSWORD_HASH = 5;
    private static final int COL_ROLE          = 6;
    private static final int COL_DOB           = 7;
    private static final int COL_BIO           = 8;
    private static final int COL_CREATED_AT    = 9;
    private static final int COL_IS_ACTIVE     = 10;

    private final ExcelWorkbookManager manager;

    // -------------------------------------------------------------------------
    // Write operations
    // -------------------------------------------------------------------------

    @Override
    public User save(User user) {
        synchronized (manager.getUsersLock()) {
            try (Workbook wb = manager.loadOrCreate(manager.getUsersPath(), SHEET_NAME, HEADERS)) {
                Sheet sheet = wb.getSheet(SHEET_NAME);

                // Attempt to update an existing row; append a new row if not found
                Row targetRow = findRowById(sheet, user.getId());
                if (targetRow == null) {
                    targetRow = sheet.createRow(sheet.getLastRowNum() + 1);
                }

                writeUserToRow(user, targetRow);
                manager.save(wb, manager.getUsersPath());
                return user;
            } catch (IOException e) {
                throw new RuntimeException("Failed to save user: " + user.getUsername(), e);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Read operations
    // -------------------------------------------------------------------------

    @Override
    public Optional<User> findById(String id) {
        return findAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return findAll().stream()
                .filter(u -> email.equalsIgnoreCase(u.getEmail()))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        synchronized (manager.getUsersLock()) {
            try (Workbook wb = manager.loadOrCreate(manager.getUsersPath(), SHEET_NAME, HEADERS)) {
                Sheet sheet = wb.getSheet(SHEET_NAME);
                List<User> users = new ArrayList<>();
                // Row 0 is the header; data starts at row 1
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row != null) {
                        users.add(readUserFromRow(row));
                    }
                }
                return users;
            } catch (IOException e) {
                throw new RuntimeException("Failed to load users", e);
            }
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    // -------------------------------------------------------------------------
    // Row <-> User mapping
    // -------------------------------------------------------------------------

    private void writeUserToRow(User user, Row row) {
        row.createCell(COL_ID).setCellValue(user.getId());
        row.createCell(COL_USERNAME).setCellValue(user.getUsername());
        row.createCell(COL_EMAIL).setCellValue(nullToEmpty(user.getEmail()));
        row.createCell(COL_PHONE).setCellValue(nullToEmpty(user.getPhone()));
        row.createCell(COL_DISPLAY_NAME).setCellValue(user.getDisplayName());
        row.createCell(COL_PASSWORD_HASH).setCellValue(user.getPasswordHash());
        row.createCell(COL_ROLE).setCellValue(user.getRole().name());
        row.createCell(COL_DOB).setCellValue(user.getDateOfBirth().toString());
        row.createCell(COL_BIO).setCellValue(nullToEmpty(user.getBio()));
        row.createCell(COL_CREATED_AT).setCellValue(user.getCreatedAt().toString());
        row.createCell(COL_IS_ACTIVE).setCellValue(String.valueOf(user.isActive()));
    }

    private User readUserFromRow(Row row) {
        return User.builder()
                .id(cell(row, COL_ID))
                .username(cell(row, COL_USERNAME))
                .email(cell(row, COL_EMAIL))
                .phone(cell(row, COL_PHONE))
                .displayName(cell(row, COL_DISPLAY_NAME))
                .passwordHash(cell(row, COL_PASSWORD_HASH))
                .role(Role.valueOf(cell(row, COL_ROLE)))
                .dateOfBirth(LocalDate.parse(cell(row, COL_DOB)))
                .bio(cell(row, COL_BIO))
                .createdAt(LocalDateTime.parse(cell(row, COL_CREATED_AT)))
                .active(Boolean.parseBoolean(cell(row, COL_IS_ACTIVE)))
                .build();
    }

    // -------------------------------------------------------------------------
    // Utilities
    // -------------------------------------------------------------------------

    private Row findRowById(Sheet sheet, String id) {
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null && id.equals(cell(row, COL_ID))) {
                return row;
            }
        }
        return null;
    }

    private String cell(Row row, int index) {
        Cell c = row.getCell(index);
        if (c == null) return "";
        return switch (c.getCellType()) {
            case STRING  -> c.getStringCellValue();
            case NUMERIC -> String.valueOf((long) c.getNumericCellValue());
            case BOOLEAN -> String.valueOf(c.getBooleanCellValue());
            default      -> "";
        };
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}