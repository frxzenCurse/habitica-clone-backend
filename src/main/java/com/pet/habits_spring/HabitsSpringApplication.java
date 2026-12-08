package com.pet.habits_spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class HabitsSpringApplication {

	public static void main(String[] args) {
		SpringApplication.run(HabitsSpringApplication.class, args);
	}
}
