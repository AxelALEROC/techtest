package com.chakray.techtest.infrastructure.config;

import com.chakray.techtest.application.service.CreateUserCommand;
import com.chakray.techtest.application.service.UserService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"dev", "test"})
public class DevTestUserSeeder implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DevTestUserSeeder.class);

    private final UserService userService;

    public DevTestUserSeeder(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (CreateUserCommand command : exampleUsers()) {
            if (userService.existsByTaxId(command.taxId())) {
                LOGGER.info("Skipping example user seed; taxId already exists: {}", command.taxId());
                continue;
            }

            userService.create(command);
            LOGGER.info("Created example user seed with taxId: {}", command.taxId());
        }
    }

    private List<CreateUserCommand> exampleUsers() {
        return List.of(
                new CreateUserCommand(
                        "Ana Torres",
                        "ana.torres@example.com",
                        "Pass1234!",
                        "5512345678",
                        "MOPA800101AB1"),
                new CreateUserCommand(
                        "Luis Perez",
                        "luis.perez@example.com",
                        "Pass1234!",
                        "+5215511122233",
                        "GODE561231GR8"),
                new CreateUserCommand(
                        "Carla Diaz",
                        "carla.diaz@example.com",
                        "Pass1234!",
                        "3312345678",
                        "XAXX010101000"));
    }
}
