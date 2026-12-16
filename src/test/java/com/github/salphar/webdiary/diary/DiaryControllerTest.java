package com.github.salphar.webdiary.diary;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DiaryController.class)
@WithMockUser
class DiaryControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DiaryService diaryService;

  @Test
  void showsDiaryListForAuthenticatedUser() throws Exception {
    List<Diary> diaries = List.of(new Diary("diary-1", LocalDate.of(2026, 12, 17), "テスト用の日記"));
    when(diaryService.getAllDiaries()).thenReturn(diaries);

    mockMvc.perform(get("/diary"))
        .andExpect(status().isOk())
        .andExpect(view().name("diary/list"))
        .andExpect(model().attribute("diaries", diaries));
  }

  @ParameterizedTest
  @ValueSource(strings = {"/diary/update", "/diary/delete"})
  void doesNotExposeUpdateOrDeleteEndpoint(String path) throws Exception {
    mockMvc.perform(post(path).with(csrf())
            .param("id", "diary-1")
            .param("date", "2026-12-17")
            .param("content", "変更後の日記"))
        .andExpect(status().isNotFound());
  }
}
