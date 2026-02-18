package agri.tech.accessmanagementservice.configuration;

import agri.tech.accessmanagementservice.entities.AppUsers;
import agri.tech.accessmanagementservice.entities.Role;
import agri.tech.accessmanagementservice.enums.RoleName;
import agri.tech.accessmanagementservice.repository.RoleRepository;
import agri.tech.accessmanagementservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initRoles();
        initAdminUser();
    }

    private void initRoles() {
        for (RoleName roleName : RoleName.values()) {
            if (!roleRepository.existsByName(roleName)) {
                Role role = Role.builder()
                        .name(roleName)
                        .description("Role " + roleName.name())
                        .build();
                roleRepository.save(role);
                log.info("Role created: {}", roleName);
            }
        }
    }

    private void initAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
            AppUsers admin = AppUsers.builder()
                    .username("admin")
                    .email("admin@agritech.com")
                    .phone("+237600000000")
                    .password(passwordEncoder.encode("admin123"))
                    .isActive(true)
                    .isLocked(false)
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
            log.info("Admin user created (username: admin, password: admin123)");
        }
    }
}
