package com.campuscycle.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页控制器
 */
@RestController
public class HomeController {
    
    /**
     * 根路径欢迎信息
     */
    @GetMapping("/")
    public String home() {
        return "Campus Cycle API Server is running! 请访问前端页面: http://localhost:5173/";
    }
}
