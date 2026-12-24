package com.epicode.sportmatch.config;

import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.entities.Role;
import com.epicode.sportmatch.entities.Sport;
import com.epicode.sportmatch.enums.RoleName;
import com.epicode.sportmatch.repositories.RoleRepository;
import com.epicode.sportmatch.repositories.SportRepository;
import com.epicode.sportmatch.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

	private final RoleRepository roleRepository;
	private final UserRepository userRepository;
	private final SportRepository sportRepository;
	private final PasswordEncoder passwordEncoder;
	private final String adminEmail;
	private final String adminPassword;
	private final String adminName;
	private final String adminSurname;

	public DataSeeder(RoleRepository roleRepository, UserRepository userRepository,
			SportRepository sportRepository, PasswordEncoder passwordEncoder,
			@Value("${app.admin.email}") String adminEmail,
			@Value("${app.admin.password}") String adminPassword,
			@Value("${app.admin.name}") String adminName,
			@Value("${app.admin.surname}") String adminSurname) {
		this.roleRepository = roleRepository;
		this.userRepository = userRepository;
		this.sportRepository = sportRepository;
		this.passwordEncoder = passwordEncoder;
		this.adminEmail = adminEmail.trim().toLowerCase();
		this.adminPassword = adminPassword;
		this.adminName = adminName;
		this.adminSurname = adminSurname;
	}

	@Override
	@Transactional
	public void run(String... args) {
		Role playerRole = findOrCreateRole(RoleName.PLAYER);
		findOrCreateRole(RoleName.MANAGER);
		Role adminRole = findOrCreateRole(RoleName.ADMIN);

		seedAdmin(playerRole, adminRole);
		seedSports();
	}

	private Role findOrCreateRole(RoleName name) {
		return roleRepository.findByName(name)
				.orElseGet(() -> roleRepository.save(new Role(name)));
	}

	private void seedAdmin(Role playerRole, Role adminRole) {
		if (userRepository.existsByEmail(adminEmail)) {
			return;
		}
		Player admin = new Player(adminEmail, passwordEncoder.encode(adminPassword), adminName, adminSurname);
		admin.addRole(playerRole);
		admin.addRole(adminRole);
		userRepository.save(admin);
		log.info("Admin account created: {}", adminEmail);
	}

	private void seedSports() {
		if (sportRepository.count() > 0) {
			return;
		}
		seedSport("Football", true, 7, 8, 11);
		seedSport("Futsal", true, 3, 5);
		seedSport("Tennis", false, 1, 2);
		seedSport("Padel", false, 2);
		log.info("Sports and formats created");
	}

	private void seedSport(String label, boolean drawAllowed, int... teamSizes) {
		Sport sport = new Sport(label);
		for (int size : teamSizes) {
			sport.addFormat(size + "VS" + size, size, drawAllowed);
		}
		sportRepository.save(sport);
	}
}
