package com.example.demo;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class GreetingControllerTest {
    @Test
    void returnsGreeting() {
        var controller = new GreetingController(new GreetingMapperImpl());
        assertThat(controller.hello("Alice").message()).isEqualTo("Bonjour Alice !");
    }
}
