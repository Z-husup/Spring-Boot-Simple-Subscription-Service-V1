package com.example.springsimplesubscriptionservicev1.infrastructure.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }

    @GetMapping("/client/creators")
    public String clientCreators() {
        return "creators";
    }

    @GetMapping("/client/subscriptions")
    public String clientSubscriptions() {
        return "subscriptions";
    }

    @GetMapping("/client/posts")
    public String clientPosts() {
        return "posts";
    }

    @GetMapping("/client/profile")
    public String clientProfile() {
        return "profile";
    }
}
