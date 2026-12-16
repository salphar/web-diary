package com.github.salphar.webdiary;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class HomeController {
  private final HomeService homeService;
  public HomeController(HomeService homeService) {
    this.homeService = homeService;
  }
  
  @GetMapping
  String returnDateTime(Model model) {
    DateSet dateSet = homeService.returnDateTime();
    model.addAttribute("dateTime", dateSet.dateTime());
    model.addAttribute("comment", dateSet.comment());
    return "home";
  }
}
