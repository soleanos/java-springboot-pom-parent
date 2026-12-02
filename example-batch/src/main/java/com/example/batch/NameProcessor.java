package com.example.batch;

import java.util.Locale;
import org.springframework.batch.infrastructure.item.ItemProcessor;

public class NameProcessor implements ItemProcessor<String, String> {
    @Override
    public String process(String name) {
        return name.strip().toUpperCase(Locale.ROOT);
    }
}
