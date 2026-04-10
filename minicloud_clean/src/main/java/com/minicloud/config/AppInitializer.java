package com.minicloud.config;

import com.minicloud.service.IamService;
import com.minicloud.service.NetworkingService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AppInitializer implements ApplicationRunner {

    private final IamService iamService;
    private final NetworkingService networkingService;

    @Override
    public void run(ApplicationArguments args) {
        iamService.seedDefaultPolicies();
        networkingService.seedDefaultVpc();
    }
}
