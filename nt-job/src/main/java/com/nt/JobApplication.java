package com.nt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication(scanBasePackages = {"com.nt"})
@EnableScheduling
@EnableAsync
@ServletComponentScan(basePackages = {"com.nt"})
@MapperScan({"com.nt.repository.**.mapper"})
public class JobApplication {

    public static void main(String[] args) {
        System.setProperty("loki.app.name", "nt-job");
        SpringApplication.run(JobApplication.class, args);
        System.out.println("====================JobApplication start completed!!!!!====================");

    }

}
