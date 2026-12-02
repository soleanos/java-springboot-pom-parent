package com.example.demo;

import org.mapstruct.Mapper;

@Mapper
public interface GreetingMapper {
    GreetingDto toDto(Greeting greeting);
}
