package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class GreetingMapperIT {
    @Autowired GreetingMapper mapper;

    @Test
    void injectsGeneratedMapper() {
        assertThat(mapper.toDto(new Greeting("Bonjour")).message()).isEqualTo("Bonjour");
    }
}
