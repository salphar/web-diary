package com.github.salphar.webdiary;

import java.time.LocalDateTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class HomeServiceTest {

  private final HomeService homeService = new HomeService();

  @ParameterizedTest
  @CsvSource({
      "0, こんばんは！",
      "4, こんばんは！",
      "5, おはようございます！",
      "10, おはようございます！",
      "11, こんにちは！",
      "17, こんにちは！",
      "18, こんばんは！",
      "23, こんばんは！"
  })
  void returnsGreetingForHourOfDay(int hour, String expectedGreeting) {
    LocalDateTime dateTime = LocalDateTime.of(2026, 12, 17, hour, 0);

    assertThat(homeService.returnDateTime(dateTime))
        .isEqualTo(new DateSet(dateTime, expectedGreeting));
  }
}
