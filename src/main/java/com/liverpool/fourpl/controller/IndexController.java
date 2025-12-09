package com.liverpool.fourpl.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {
    @GetMapping("/")
    public String index(){
        return "redirect:/Login/login-loginIndex.action";
    }
    
    @GetMapping("/Login")
    public String indexLogin(){
        return "redirect:/Login/login-loginIndex.action";
    }
    
    @GetMapping("/login")
    public String indexlogin(){
        return "redirect:/Login/login-loginIndex.action";
    }
}
