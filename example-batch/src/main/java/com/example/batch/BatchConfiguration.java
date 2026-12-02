package com.example.batch;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
public class BatchConfiguration {
    private static final Logger log = LoggerFactory.getLogger(BatchConfiguration.class);

    @Bean
    NameProcessor nameProcessor() {
        return new NameProcessor();
    }

    @Bean
    ItemWriter<String> nameWriter(JdbcTemplate jdbc) {
        return chunk -> {
            for (String name : chunk.getItems()) {
                jdbc.update("INSERT INTO processed_names (name) VALUES (?)", name);
                log.info("Nom traité : {}", name);
            }
        };
    }

    @Bean
    Step normalizeNamesStep(JobRepository repository, PlatformTransactionManager transactionManager,
                            NameProcessor processor, ItemWriter<String> nameWriter) {
        return new StepBuilder("normalizeNamesStep", repository)
                .<String, String>chunk(2)
                .transactionManager(transactionManager)
                .reader(new ListItemReader<>(List.of("alice", "bob", "charlie")))
                .processor(processor)
                .writer(nameWriter)
                .build();
    }

    @Bean
    Job normalizeNamesJob(JobRepository repository, Step normalizeNamesStep) {
        return new JobBuilder("normalizeNamesJob", repository)
                .start(normalizeNamesStep)
                .build();
    }
}
