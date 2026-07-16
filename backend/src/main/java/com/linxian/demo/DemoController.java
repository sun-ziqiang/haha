package com.linxian.demo;

import com.linxian.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 连通性 Demo 接口。同时暴露 C 端与 B 端两个端点，
 * 用于验证前台/后台均可连通后端与数据库。
 */
@RestController
@RequestMapping("/api")
public class DemoController {

    private final DemoService demoService;

    public DemoController(DemoService demoService) {
        this.demoService = demoService;
    }

    /** C 端 Demo 端点 */
    @GetMapping("/c/demo")
    public ApiResponse<List<Demo>> listC() {
        return ApiResponse.success(demoService.findAll());
    }

    /** B 端 Demo 端点 */
    @GetMapping("/b/demo")
    public ApiResponse<List<Demo>> listB() {
        return ApiResponse.success(demoService.findAll());
    }
}
