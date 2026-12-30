package ma.fstsettat.workflowrh.config;

import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * F7 - Bootstrap des données initiales.
 * Les rôles sont créés dans tous les environnements (le circuit de validation FN12
 * en dépend). Les comptes de démonstration (admin, user, disabled) ne sont créés
 * que si les propriétés correspondantes sont activées (dev/test, jamais en prod).
 */
@Configuration
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Value("${app.init.admin.enabled:false}")
    private boolean adminEnabled;

    @Value("${app.init.admin.password:Admin123!}")
    private String initialAdminPassword;

    @Value("${app.init.demo-users.enabled:false}")
    private boolean demoUsersEnabled;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository, UserService userService) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init(ApplicationReadyEvent ev) {
        // Ensure all roles exist
        for (RoleName rn : RoleName.values()) {
            this.roleRepository.findByName(rn).orElseGet(() -> this.roleRepository.save(new Role(rn)));
        }

        if (this.adminEnabled) {
            this.creerAdmin();
        }

        if (this.demoUsersEnabled) {
            this.creerUtilisateurDemo();
            this.creerUtilisateurDesactive();
        }
    }

    private void creerAdmin() {
        final String adminEmail = "admin@localhost";

        if (this.userRepository.existsByEmail(adminEmail)) {
            System.out.println("Initial admin already exists: " + adminEmail);
            return;
        }

        // Use the existing service to create the initial admin user
        Role adminRole = this.roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("Admin role should exist"));

        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName("admin");
        dto.setLastName("admin");
        dto.setEmail(adminEmail);
        dto.setPassword(this.initialAdminPassword);
        dto.setRoleId(adminRole.getId());

        try {
            this.userService.createUser(dto);
            // Log only email, do not expose password in logs
            System.out.println("Initial admin created: " + adminEmail);
        } catch (Exception e) {
            System.out.println("Failed to create initial admin: " + e.getMessage());
        }
    }

    private void creerUtilisateurDemo() {
        // Create a non-admin test user for development if not present
        final String userEmail = "user@localhost";
        if (!this.userRepository.existsByEmail(userEmail)) {
            Role userRole = this.roleRepository.findByName(RoleName.EMPLOYE)
                    .orElseThrow(() -> new IllegalStateException("EMPLOYE role should exist"));

            CreateUserDTO userDto = new CreateUserDTO();
            userDto.setFirstName("Test");
            userDto.setLastName("User");
            userDto.setEmail(userEmail);
            userDto.setPassword("User123!");
            userDto.setRoleId(userRole.getId());

            try {
                this.userService.createUser(userDto);
                System.out.println("Initial non-admin created: " + userEmail);
            } catch (Exception e) {
                System.out.println("Failed to create initial non-admin: " + e.getMessage());
            }
        }
    }

    private void creerUtilisateurDesactive() {
        // Create a disabled user for testing login denial
        final String disabledEmail = "disabled@localhost";
        if (!this.userRepository.existsByEmail(disabledEmail)) {
            Role userRole = this.roleRepository.findByName(RoleName.EMPLOYE)
                    .orElseThrow(() -> new IllegalStateException("EMPLOYE role should exist"));

            CreateUserDTO disabledDto = new CreateUserDTO();
            disabledDto.setFirstName("Disabled");
            disabledDto.setLastName("User");
            disabledDto.setEmail(disabledEmail);
            disabledDto.setPassword("Disabled123!");
            disabledDto.setRoleId(userRole.getId());

            try {
                var created = this.userService.createUser(disabledDto);
                // logically delete the user so active=false
                this.userService.deleteUser(created.getId());
                System.out.println("Initial disabled user created: " + disabledEmail);
            } catch (Exception e) {
                System.out.println("Failed to create initial disabled user: " + e.getMessage());
            }
        }
    }
}