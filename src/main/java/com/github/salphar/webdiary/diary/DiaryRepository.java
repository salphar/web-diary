package com.github.salphar.webdiary.diary;

import java.util.List;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DiaryRepository {
  private final JdbcTemplate jdbcTemplate;

  public DiaryRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public void addDiary(Diary diary) {
    String sql = "INSERT INTO diaries VALUES (?, ?, ?)";
    jdbcTemplate.update(sql, diary.id(), diary.date(), diary.content());
  }

  public void deleteDiary(String id) {
    String sql = "DELETE FROM diaries WHERE id = ?";
    jdbcTemplate.update(sql, id);
  }

  public void updateDiary(Diary diary) {
    String sql = "UPDATE diaries SET date = ?, content = ? WHERE id = ?";
    jdbcTemplate.update(sql, diary.date(), diary.content(), diary.id());
  }

  public List<Diary> getAllDiaries() {
    String sql = "SELECT * FROM diaries";
    return jdbcTemplate.query(sql, new DataClassRowMapper<>(Diary.class));
  }

}
