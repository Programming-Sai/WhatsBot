package com.yourorg.whatsbot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.cdimascio.dotenv.Dotenv;


@RestController
public class HelloController {

    private final Dotenv dotenv = Dotenv.load();


    @GetMapping("/")
    public String root() {
        String token = dotenv.get("TEST_VARIABLE");
        return "WhatsBot is alive! \n Token: " + token;
    }
}
