package br.com.logitrack.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoUserBootstrap implements ApplicationRunner {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String displayName;
    private final String password;

    public DemoUserBootstrap(
            AppUserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.bootstrap-email:}") String email,
            @Value("${app.security.bootstrap-name:Administrador}") String displayName,
            @Value("${app.security.bootstrap-password:}") String password
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        this.displayName = displayName == null || displayName.isBlank() ? "Administrador" : displayName.trim();
        this.password = password == null ? "" : password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            if (users.count() == 0) {
                throw new IllegalStateException(
                        "Configure AUTH_BOOTSTRAP_EMAIL e AUTH_BOOTSTRAP_PASSWORD para criar o primeiro usuário.");
            }
            return;
        }
        if (password.length() < 12) {
            throw new IllegalStateException("AUTH_BOOTSTRAP_PASSWORD precisa ter ao menos 12 caracteres.");
        }
        if (!users.existsByEmailIgnoreCase(email)) {
            users.save(new AppUser(email, displayName, passwordEncoder.encode(password)));
        }
    }
}

