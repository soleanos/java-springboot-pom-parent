package com.example.demo;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MockitoAgentTest {
    @Test
    void canMockFinalClass() {
        Greeting greeting = mock(Greeting.class);
        when(greeting.getMessage()).thenReturn("mocked");
        assertThat(greeting.getMessage()).isEqualTo("mocked");
    }
}
