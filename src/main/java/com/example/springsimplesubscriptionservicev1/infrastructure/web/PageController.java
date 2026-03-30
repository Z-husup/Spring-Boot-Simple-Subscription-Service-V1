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

    @GetMapping("/creator/dashboard")
    public String creatorDashboard() {
        return "creator-dashboard";
    }

    @GetMapping("/creator/register")
    public String creatorRegister() {
        return "creator-register";
    }

    @GetMapping("/creator/profile")
    public String creatorProfile() {
        return "creator-profile";
    }

    @GetMapping("/client/profile")
    public String clientProfile() {
        return "profile";
    }
}
