package com.github.salphar.webdiary;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

@Service
public class HomeService {
  
  public DateSet returnDateTime() {
    return returnDateTime(LocalDateTime.now());
  }

  DateSet returnDateTime(LocalDateTime dateTime) {
    String comment;
    int hour = dateTime.getHour();
    if ((0 <= hour && hour <= 4) || (18 <= hour && hour <=24)) {
      comment = "こんばんは！";
    } else if (5 <= hour && hour <= 10) {
      comment = "おはようございます！";
    } else if (11 <= hour && hour <= 17) {
      comment = "こんにちは！";
    } else {
      comment = "お疲れ様です！";
    }
    DateSet dateSet = new DateSet(dateTime, comment);
    return dateSet;
  }
}
