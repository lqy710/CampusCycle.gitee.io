package com.campuscycle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CampusCycleApplication {

	public static void main(String[] args) {
		// 强制设置系统编码为UTF-8
		System.setProperty("file.encoding", "UTF-8");
		System.setProperty("sun.jnu.encoding", "UTF-8");
		
		SpringApplication.run(CampusCycleApplication.class, args);
	}

}
