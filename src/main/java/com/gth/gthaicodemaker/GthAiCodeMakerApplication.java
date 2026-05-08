package com.gth.gthaicodemaker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableAspectJAutoProxy(exposeProxy = true)
@SpringBootApplication
public class GthAiCodeMakerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GthAiCodeMakerApplication.class, args);
    }

}
