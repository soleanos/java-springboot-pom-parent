package com.example.batch;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class BatchJobIT {
    @Autowired
    JdbcTemplate jdbc;

    @Test
    void processesAllNamesAtStartup() {
        assertThat(jdbc.queryForList("SELECT name FROM processed_names ORDER BY id", String.class))
                .containsExactly("ALICE", "BOB", "CHARLIE");
        assertThat(jdbc.queryForObject("SELECT STATUS FROM BATCH_JOB_EXECUTION", String.class))
                .isEqualTo("COMPLETED");
    }
}
