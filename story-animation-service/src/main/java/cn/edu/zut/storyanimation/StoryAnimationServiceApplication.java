package cn.edu.zut.storyanimation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class StoryAnimationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StoryAnimationServiceApplication.class, args);
    }
}
