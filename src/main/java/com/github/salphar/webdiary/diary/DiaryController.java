package com.github.salphar.webdiary.diary;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DiaryController {
  
  @GetMapping("/diary")
  public String listDiaries(Model model) {

    List<Diary> diaries = new ArrayList<>();
    diaries.add(new Diary(LocalDate.of(2026, 12, 11), "Diary content 1"));

    model.addAttribute("diaries", diaries);
    return "diary/list";
  }
  
}
