package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {
    private final GreetingMapper mapper;

    public GreetingController(GreetingMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping("/api/hello")
    public GreetingDto hello(@RequestParam(defaultValue = "World") String name) {
        return mapper.toDto(new Greeting("Bonjour " + name + " !"));
    }
}
