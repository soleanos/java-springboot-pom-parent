package com.example.demo;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class GreetingMapperTest {
    @Test
    void mapsGreeting() {
        var mapper = new GreetingMapperImpl();
        assertThat(mapper.toDto(new Greeting("Bonjour")).message()).isEqualTo("Bonjour");
    }
}
