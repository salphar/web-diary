package com.github.salphar.webdiary.diary;

import java.nio.file.Path;
import java.time.LocalDate;

import com.github.salphar.webdiary.WebdiaryApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class DiaryPersistenceTest {

  @Test
  void readsSavedDiaryAfterReopeningDatabase(@TempDir Path directory) {
    Path database = directory.resolve("webdiary");
    String jdbcUrl = "jdbc:h2:file:" + database + ";DB_CLOSE_ON_EXIT=FALSE";
    LocalDate date = LocalDate.of(2026, 12, 17);
    String content = "ファイルに保存した日記";
    Diary savedDiary;

    try (var application = startApplication(jdbcUrl)) {
      DiaryService diaryService = application.getBean(DiaryService.class);
      diaryService.addDiary(date, content);
      savedDiary = diaryService.getAllDiaries().getFirst();
      assertThat(savedDiary.content()).isEqualTo(content);
    }

    assertThat(directory.resolve("webdiary.mv.db")).isRegularFile();

    try (var application = startApplication(jdbcUrl)) {
      DiaryService diaryService = application.getBean(DiaryService.class);
      assertThat(diaryService.getAllDiaries()).containsExactly(savedDiary);
    }
  }

  private ConfigurableApplicationContext startApplication(String jdbcUrl) {
    return new SpringApplicationBuilder(WebdiaryApplication.class)
        .web(WebApplicationType.NONE)
        .run("--spring.datasource.url=" + jdbcUrl);
  }
}
