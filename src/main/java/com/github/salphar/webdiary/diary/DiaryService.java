package com.github.salphar.webdiary.diary;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class DiaryService {
  private final DiaryRepository diaryRepository;

  public DiaryService(DiaryRepository diaryRepository) {
    this.diaryRepository = diaryRepository;
  }

  public void addDiary(LocalDate date, String content) {
    Diary diary = new Diary(date, content);
    diaryRepository.addDiary(diary);
  }

  public void deleteDiary(String id) {
    diaryRepository.deleteDiary(id);
  }

  public void updateDiary(String id, LocalDate date, String content) {
    Diary diary = new Diary(id, date, content);
    diaryRepository.updateDiary(diary);
  }

  public List<Diary> getAllDiaries() {
    return diaryRepository.getAllDiaries();
  }
}
