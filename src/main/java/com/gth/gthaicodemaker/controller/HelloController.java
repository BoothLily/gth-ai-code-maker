package com.gth.gthaicodemaker.controller;

import com.gth.gthaicodemaker.common.BaseResponse;
import com.gth.gthaicodemaker.common.ResultUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
public class HelloController {
    @GetMapping("/test")
    public BaseResponse<String> hello() {
        System.out.println("test hello world");
        return ResultUtils.success("test hello world") ;
    }
}
