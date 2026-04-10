package com.minicloud;

import com.minicloud.model.*;
import com.minicloud.service.IamService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MiniCloudApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiniCloudApplication.class, args);
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║        MiniCloud Console is Running          ║");
        System.out.println("║    Open: http://localhost:8080               ║");
        System.out.println("║    Login: admin / minicloud123               ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");
    }

    @Bean
    CommandLineRunner seedData(IamService iamService) {
        return args -> {
            // Seed default admin user
            if (!iamService.userExists("admin")) {
                IamUser admin = new IamUser();
                admin.setUsername("admin");
                admin.setEmail("admin@minicloud.local");
                admin.setPassword("minicloud123");
                admin.setRole("ADMIN");
                admin.setStatus("ACTIVE");
                iamService.createUser(admin);
            }

            // Seed a developer user
            if (!iamService.userExists("developer")) {
                IamUser dev = new IamUser();
                dev.setUsername("developer");
                dev.setEmail("dev@minicloud.local");
                dev.setPassword("dev123456");
                dev.setRole("DEVELOPER");
                dev.setStatus("ACTIVE");
                iamService.createUser(dev);
            }
        };
    }
}
