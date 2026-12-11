package com.github.salphar.webdiary.diary;

import java.time.LocalDate;

public record Diary(LocalDate date, String content) {
  
}
