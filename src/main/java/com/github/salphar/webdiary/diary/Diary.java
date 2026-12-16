package com.github.salphar.webdiary.diary;

import java.time.LocalDate;
import java.util.UUID;

public record Diary(String id, LocalDate date, String content) {
  public Diary(String id, LocalDate date, String content) {
    this.id = id;
    this.date = date;
    this.content = content;
  }

  public Diary(LocalDate date, String content) {
    String id = UUID.randomUUID().toString();
    this(id, date, content);
  }
}
