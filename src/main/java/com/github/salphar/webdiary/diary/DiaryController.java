package com.github.salphar.webdiary.diary;

import java.time.LocalDate;
import java.util.List;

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
    model.addAttribute("diaries", diaries);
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
