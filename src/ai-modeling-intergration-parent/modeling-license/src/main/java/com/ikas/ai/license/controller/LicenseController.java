package com.ikas.ai.license.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: wang.qining
 * @date: 2024/11/4 14:27
 */
@RestController
@RequestMapping("/license")
public class LicenseController {

    @GetMapping("/getLicense")
    public Boolean getLicense() {
        return true;
    }
}
