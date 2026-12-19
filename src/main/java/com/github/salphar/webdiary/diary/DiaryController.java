package com.github.salphar.webdiary.diary;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/diary")
public class DiaryController {
  private final DiaryService diaryService;
  public DiaryController(DiaryService diaryService) {
    this.diaryService = diaryService;
  }

  @GetMapping
  public String listDiaries(Model model) {
    List<Diary> diaries = diaryService.getAllDiaries();
    Map<YearMonth, List<Diary>> diariesByMonth = diaries.stream()
        .sorted(Comparator.comparing(Diary::date).reversed())
        .collect(Collectors.groupingBy(
            diary -> YearMonth.from(diary.date()), LinkedHashMap::new, Collectors.toList()));
    model.addAttribute("diaries", diaries);
    model.addAttribute("diariesByMonth", diariesByMonth);
    return "diary/list";
  }

  @GetMapping("/create")
  public String showCreateForm(Model model) {
    LocalDate localDate = LocalDate.now();
    model.addAttribute("date", localDate);
    return "diary/create";
  }

  @PostMapping("/create")
  public String createDiary(@RequestParam LocalDate date, @RequestParam String content) {
    diaryService.addDiary(date, content);
    return "redirect:/diary";
  }
}
