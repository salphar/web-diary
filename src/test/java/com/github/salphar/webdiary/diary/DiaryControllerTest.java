package com.github.salphar.webdiary.diary;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DiaryController.class)
class DiaryControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  @WithMockUser
  void showsDiaryListForAuthenticatedUser() throws Exception {
    mockMvc.perform(get("/diary"))
        .andExpect(status().isOk())
        .andExpect(view().name("diary/list"))
        .andExpect(model().attributeExists("diaries"));
  }
}
