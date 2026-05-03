package com.cogent.twitter.infrastructure.excel;

import com.cogent.twitter.domain.model.Tweet;
import com.cogent.twitter.domain.model.Visibility;
import com.cogent.twitter.domain.repository.TweetRepository;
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
import java.util.Optional;

/**
 * Excel-backed implementation of {@link TweetRepository}.
 *
 * Sheet layout (tweets.xlsx / "Tweets"):
 *  0  id
 *  1  author_id
 *  2  content
 *  3  visibility
 *  4  created_at
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class ExcelTweetRepository implements TweetRepository {

    private static final String   SHEET_NAME = "Tweets";
    private static final String[] HEADERS    = {
            "id", "author_id", "content", "visibility", "created_at"
    };

    private static final int COL_ID         = 0;
    private static final int COL_AUTHOR_ID  = 1;
    private static final int COL_CONTENT    = 2;
    private static final int COL_VISIBILITY = 3;
    private static final int COL_CREATED_AT = 4;

    private final ExcelWorkbookManager manager;

    @Override
    public Tweet save(Tweet tweet) {
        synchronized (manager.getTweetsLock()) {
            try (Workbook wb = manager.loadOrCreate(manager.getTweetsPath(), SHEET_NAME, HEADERS)) {
                Sheet sheet = wb.getSheet(SHEET_NAME);

                Row targetRow = findRowById(sheet, tweet.getId());
                if (targetRow == null) {
                    targetRow = sheet.createRow(sheet.getLastRowNum() + 1);
                }

                writeTweetToRow(tweet, targetRow);
                manager.save(wb, manager.getTweetsPath());
                return tweet;
            } catch (IOException e) {
                throw new RuntimeException("Failed to save tweet", e);
            }
        }
    }

    @Override
    public Optional<Tweet> findById(String id) {
        return findAll().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Tweet> findByAuthorId(String authorId) {
        return findAll().stream()
                .filter(t -> t.getAuthorId().equals(authorId))
                .toList();
    }

    @Override
    public List<Tweet> findAll() {
        synchronized (manager.getTweetsLock()) {
            try (Workbook wb = manager.loadOrCreate(manager.getTweetsPath(), SHEET_NAME, HEADERS)) {
                Sheet sheet = wb.getSheet(SHEET_NAME);
                List<Tweet> tweets = new ArrayList<>();
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row != null) {
                        tweets.add(readTweetFromRow(row));
                    }
                }
                return tweets;
            } catch (IOException e) {
                throw new RuntimeException("Failed to load tweets", e);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Row <-> Tweet mapping
    // -------------------------------------------------------------------------

    private void writeTweetToRow(Tweet tweet, Row row) {
        row.createCell(COL_ID).setCellValue(tweet.getId());
        row.createCell(COL_AUTHOR_ID).setCellValue(tweet.getAuthorId());
        row.createCell(COL_CONTENT).setCellValue(tweet.getContent());
        row.createCell(COL_VISIBILITY).setCellValue(tweet.getVisibility().name());
        row.createCell(COL_CREATED_AT).setCellValue(tweet.getCreatedAt().toString());
    }

    private Tweet readTweetFromRow(Row row) {
        return Tweet.builder()
                .id(cell(row, COL_ID))
                .authorId(cell(row, COL_AUTHOR_ID))
                .content(cell(row, COL_CONTENT))
                .visibility(Visibility.valueOf(cell(row, COL_VISIBILITY)))
                .createdAt(LocalDateTime.parse(cell(row, COL_CREATED_AT)))
                .build();
    }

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
            default      -> "";
        };
    }
}