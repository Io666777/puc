package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BookingPageController {

    @GetMapping("/")
    public String bookingPage() {
        return "booking";
    }

    @GetMapping("/admin")
    public String adminPage(Model model) {
        model.addAttribute("admin", true);
        return "booking";
    }
}
