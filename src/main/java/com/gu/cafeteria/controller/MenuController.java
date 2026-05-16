package com.gu.cafeteria.controller;

import com.gu.cafeteria.models.MenuItem;
import com.gu.cafeteria.services.MenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@Controller
public class MenuController {

  private final MenuService menuService;

  public MenuController(MenuService menuService) {
    this.menuService = menuService;
  }

  /** Serves the main landing page. */
  @GetMapping("/")
  public String index(Model model) {
    model.addAttribute("menuGroups", menuService.getGroupedByCategory());
    return "index";
  }

  /** REST endpoint — returns full menu as JSON. */
  @GetMapping("/api/menu")
  @ResponseBody
  public ResponseEntity<Map<String, List<MenuItem>>> getMenu() {
    return ResponseEntity.ok(menuService.getGroupedByCategory());
  }
}
