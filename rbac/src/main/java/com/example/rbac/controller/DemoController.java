package com.example.rbac.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @GetMapping("/admin")
    public String admin() {
        return "Admin access";
    }

    @GetMapping("/manager")
    public String manager() {
        return "Manager access";
    }

    @GetMapping("/user")
    public String user() {
        return "User access";
    }
}
