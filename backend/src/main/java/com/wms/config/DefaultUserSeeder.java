package com.wms.config;

import com.wms.model.AppUser;
import com.wms.model.UserRole;
import com.wms.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultUserSeeder implements ApplicationRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.seed-users:true}")
    private boolean seedUsers;

    @Value("${app.security.default-admin-email:admin@wms.local}")
    private String adminEmail;

    @Value("${app.security.default-admin-password:Admin@123}")
    private String adminPassword;

    @Value("${app.security.default-manager-email:manager@wms.local}")
    private String managerEmail;

    @Value("${app.security.default-manager-password:Manager@123}")
    private String managerPassword;

    @Value("${app.security.default-staff-email:staff@wms.local}")
    private String staffEmail;

    @Value("${app.security.default-staff-password:Staff@123}")
    private String staffPassword;

    public DefaultUserSeeder(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedUsers) {
            return;
        }

        seedUser(adminEmail, "System Admin", adminPassword, UserRole.ADMIN);
        seedUser(managerEmail, "Warehouse Manager", managerPassword, UserRole.MANAGER);
        seedUser(staffEmail, "Warehouse Staff", staffPassword, UserRole.STAFF);
    }

    private void seedUser(String email, String name, String password, UserRole role) {
        if (appUserRepository.existsByEmail(email.toLowerCase())) {
            return;
        }

        AppUser user = new AppUser();
        user.setEmail(email.toLowerCase());
        user.setName(name);
        user.setProvider("local");
        user.setRole(role);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setCreatedBy("system");
        user.setUpdatedBy("system");
        appUserRepository.save(user);
    }
}
