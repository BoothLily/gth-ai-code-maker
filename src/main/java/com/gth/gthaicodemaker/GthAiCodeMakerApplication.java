package com.gth.gthaicodemaker;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableAspectJAutoProxy(exposeProxy = true)
@SpringBootApplication
@MapperScan("com.gth.gthaicodemaker.mapper")
public class GthAiCodeMakerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GthAiCodeMakerApplication.class, args);
    }

}
