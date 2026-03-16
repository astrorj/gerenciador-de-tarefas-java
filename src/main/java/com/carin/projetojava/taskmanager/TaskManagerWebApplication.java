package com.carin.projetojava.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import com.carin.projetojava.taskmanager.web.TaskManagerWebConfig;

@SpringBootApplication
@Import(TaskManagerWebConfig.class)
public class TaskManagerWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskManagerWebApplication.class, args);
    }
}
