package com.example.batch;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class NameProcessorTest {
    @Test
    void normalizesName() {
        assertThat(new NameProcessor().process(" alice ")).isEqualTo("ALICE");
    }
}
