package com.chakray.techtest.infrastructure.config;

import com.chakray.techtest.application.service.CreateUserCommand;
import com.chakray.techtest.application.service.UserService;
import com.chakray.techtest.domain.model.Address;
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
                        "MOPA800101AB1",
                        List.of(address(
                                "Av. Reforma 100",
                                "Ciudad de Mexico",
                                "CDMX",
                                "Mexico",
                                "06600"))),
                new CreateUserCommand(
                        "Luis Perez",
                        "luis.perez@example.com",
                        "Pass1234!",
                        "+5215511122233",
                        "GODE561231GR8",
                        List.of(address(
                                "Calle 5 #240",
                                "Monterrey",
                                "Nuevo Leon",
                                "Mexico",
                                "64000"))),
                new CreateUserCommand(
                        "Carla Diaz",
                        "carla.diaz@example.com",
                        "Pass1234!",
                        "3312345678",
                        "XAXX010101000",
                        List.of(address(
                                "Av. Vallarta 321",
                                "Guadalajara",
                                "Jalisco",
                                "Mexico",
                                "44100"))));
    }

    private Address address(String street, String city, String state, String country, String zipCode) {
        return new Address(street, city, state, country, zipCode);
    }
}
