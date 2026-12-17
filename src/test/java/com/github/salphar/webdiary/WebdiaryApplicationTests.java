package com.github.salphar.webdiary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webdiary-test;DB_CLOSE_ON_EXIT=FALSE")
@AutoConfigureMockMvc
@WithMockUser
class WebdiaryApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void rendersHomeWithCurrentTimeAndDiaryLinks() throws Exception {
		MvcResult result = mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(view().name("home"))
				.andExpect(model().attribute("dateTime", instanceOf(LocalDateTime.class)))
				.andExpect(model().attributeExists("comment"))
				.andExpect(content().string(containsString("href=\"/diary\"")))
				.andExpect(content().string(containsString("href=\"/diary/create\"")))
				.andReturn();

		var homeModel = result.getModelAndView().getModel();
		var dateTime = (LocalDateTime) homeModel.get("dateTime");
		String formattedDateTime = dateTime.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));
		assertThat(result.getResponse().getContentAsString())
				.contains((String) homeModel.get("comment"), formattedDateTime);
	}

	@Test
	@Transactional
	void createsDiaryAndShowsItInTheList() throws Exception {
		String date = "2026-12-17";
		String diaryContent = "統合テストで登録した日記";

		mockMvc.perform(get("/diary/create"))
				.andExpect(status().isOk())
				.andExpect(view().name("diary/create"))
				.andExpect(model().attribute("date", instanceOf(LocalDate.class)))
				.andExpect(content().string(containsString("action=\"/diary/create\"")));

		mockMvc.perform(post("/diary/create").with(csrf())
				.param("date", date)
				.param("content", diaryContent))
				.andExpect(status().isFound())
				.andExpect(redirectedUrl("/diary"));

		mockMvc.perform(get("/diary"))
				.andExpect(status().isOk())
				.andExpect(view().name("diary/list"))
				.andExpect(content().string(containsString(date)))
				.andExpect(content().string(containsString(diaryContent)));
	}
}
