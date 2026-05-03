package com.cogent.twitter.infrastructure.excel;

import com.cogent.twitter.domain.model.Follower;
import com.cogent.twitter.domain.repository.FollowerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel-backed implementation of {@link FollowerRepository}.
 *
 * Sheet layout (followers.xlsx / "Followers"):
 *  0  follower_id   (the user who pressed "Follow")
 *  1  following_id  (the user being followed)
 *  2  created_at
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class ExcelFollowerRepository implements FollowerRepository {

    private static final String   SHEET_NAME = "Followers";
    private static final String[] HEADERS    = { "follower_id", "following_id", "created_at" };

    private static final int COL_FOLLOWER_ID  = 0;
    private static final int COL_FOLLOWING_ID = 1;
    private static final int COL_CREATED_AT   = 2;

    private final ExcelWorkbookManager manager;

    @Override
    public Follower save(Follower follower) {
        synchronized (manager.getFollowersLock()) {
            try (Workbook wb = manager.loadOrCreate(manager.getFollowersPath(), SHEET_NAME, HEADERS)) {
                Sheet sheet = wb.getSheet(SHEET_NAME);
                Row newRow  = sheet.createRow(sheet.getLastRowNum() + 1);
                writeFollowerToRow(follower, newRow);
                manager.save(wb, manager.getFollowersPath());
                return follower;
            } catch (IOException e) {
                throw new RuntimeException("Failed to save follower relationship", e);
            }
        }
    }

    @Override
    public void delete(String followerId, String followingId) {
        synchronized (manager.getFollowersLock()) {
            try (Workbook wb = manager.loadOrCreate(manager.getFollowersPath(), SHEET_NAME, HEADERS)) {
                Sheet sheet     = wb.getSheet(SHEET_NAME);
                int   rowToKill = -1;

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row != null
                            && followerId.equals(cell(row, COL_FOLLOWER_ID))
                            && followingId.equals(cell(row, COL_FOLLOWING_ID))) {
                        rowToKill = i;
                        break;
                    }
                }

                if (rowToKill != -1) {
                    // Shift rows up to close the gap
                    sheet.removeRow(sheet.getRow(rowToKill));
                    if (rowToKill < sheet.getLastRowNum()) {
                        sheet.shiftRows(rowToKill + 1, sheet.getLastRowNum(), -1);
                    }
                    manager.save(wb, manager.getFollowersPath());
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete follower relationship", e);
            }
        }
    }

    @Override
    public boolean exists(String followerId, String followingId) {
        return findAll().stream()
                .anyMatch(f -> f.getFollowerId().equals(followerId)
                            && f.getFollowingId().equals(followingId));
    }

    @Override
    public List<Follower> findByFollowerId(String followerId) {
        return findAll().stream()
                .filter(f -> f.getFollowerId().equals(followerId))
                .toList();
    }

    @Override
    public List<Follower> findByFollowingId(String followingId) {
        return findAll().stream()
                .filter(f -> f.getFollowingId().equals(followingId))
                .toList();
    }

    private List<Follower> findAll() {
        synchronized (manager.getFollowersLock()) {
            try (Workbook wb = manager.loadOrCreate(manager.getFollowersPath(), SHEET_NAME, HEADERS)) {
                Sheet sheet = wb.getSheet(SHEET_NAME);
                List<Follower> followers = new ArrayList<>();
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row != null) {
                        followers.add(readFollowerFromRow(row));
                    }
                }
                return followers;
            } catch (IOException e) {
                throw new RuntimeException("Failed to load followers", e);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Row <-> Follower mapping
    // -------------------------------------------------------------------------

    private void writeFollowerToRow(Follower follower, Row row) {
        row.createCell(COL_FOLLOWER_ID).setCellValue(follower.getFollowerId());
        row.createCell(COL_FOLLOWING_ID).setCellValue(follower.getFollowingId());
        row.createCell(COL_CREATED_AT).setCellValue(follower.getCreatedAt().toString());
    }

    private Follower readFollowerFromRow(Row row) {
        return Follower.builder()
                .followerId(cell(row, COL_FOLLOWER_ID))
                .followingId(cell(row, COL_FOLLOWING_ID))
                .createdAt(LocalDateTime.parse(cell(row, COL_CREATED_AT)))
                .build();
    }

    private String cell(Row row, int index) {
        Cell c = row.getCell(index);
        if (c == null) return "";
        return switch (c.getCellType()) {
            case STRING  -> c.getStringCellValue();
            case NUMERIC -> String.valueOf((long) c.getNumericCellValue());
            default      -> "";
        };
    }
}