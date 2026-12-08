package vn.restauranthub.modules.user.service;

import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.restauranthub.common.security.Role;
import vn.restauranthub.modules.user.api.CreateUserCommand;
import vn.restauranthub.modules.user.api.UserAccountFacade;

@Component
@Profile("dev")
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true")
public class DevDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final UserAccountFacade userAccountFacade;
    private final PasswordEncoder passwordEncoder;
    private final String devSeedPassword;

    public DevDataSeeder(
            UserAccountFacade userAccountFacade,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.dev-password}") String devSeedPassword) {
        if (devSeedPassword == null || devSeedPassword.isBlank()) {
            throw new IllegalStateException("DEV_SEED_PASSWORD must be configured when dev seeding is enabled");
        }
        this.userAccountFacade = userAccountFacade;
        this.passwordEncoder = passwordEncoder;
        this.devSeedPassword = devSeedPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<SeedAccount> accounts = List.of(
                new SeedAccount("admin", "Quản trị viên", "admin@restauranthub.vn", Role.ADMIN),
                new SeedAccount("reception", "Lễ tân", "reception@restauranthub.vn", Role.RECEPTIONIST),
                new SeedAccount("chef", "Bếp trưởng", "chef@restauranthub.vn", Role.CHEF),
                new SeedAccount("waiter", "Nhân viên phục vụ", "waiter@restauranthub.vn", Role.WAITER),
                new SeedAccount("cashier", "Thu ngân", "cashier@restauranthub.vn", Role.CASHIER),
                new SeedAccount("driver", "Nhân viên giao hàng", "driver@restauranthub.vn", Role.DELIVERY_DRIVER),
                new SeedAccount("customer", "Khách hàng mẫu", "customer@restauranthub.vn", Role.CUSTOMER)
        );

        int createdCount = 0;
        String encodedPassword = passwordEncoder.encode(devSeedPassword);
        for (SeedAccount account : accounts) {
            if (!userAccountFacade.existsByUsername(account.username())) {
                userAccountFacade.createUser(new CreateUserCommand(
                        account.username(),
                        encodedPassword,
                        account.fullName(),
                        null,
                        account.email(),
                        Set.of(account.role())
                ));
                createdCount++;
            }
        }
        log.info("DevDataSeeder verified {} role accounts ({} newly created)", accounts.size(), createdCount);
    }

    private record SeedAccount(String username, String fullName, String email, Role role) {
    }
}
