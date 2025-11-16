// package com.example.ap.projects.civic_watch.utils;

// import com.example.ap.projects.civic_watch.entity.User;
// import com.example.ap.projects.civic_watch.repository.UserRepository;
// import lombok.RequiredArgsConstructor;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Component;

// import java.util.Arrays;
// import java.util.List;

// @Component
// @RequiredArgsConstructor
// public class UserSeeder implements CommandLineRunner {

//     private final UserRepository userRepository;
//     private final PasswordEncoder passwordEncoder;

//     @Override
//     public void run(String... args) {
//         if (userRepository.count() == 0) {
//             // Hash passwords properly
//             String adminPassword = passwordEncoder.encode("admin123");
//             String user1Password = passwordEncoder.encode("user123");
//             String user2Password = passwordEncoder.encode("user123");
//             String officerPassword = passwordEncoder.encode("officer123");
//             String verifiedPassword = passwordEncoder.encode("verified123");

//             List<User> users = Arrays.asList(
//                     new User(0, "admin@example.com", "admin_user", "9876543210", adminPassword, Userrole.ADMIN, null, null),
//                     new User(0, "user1@example.com", "rahul_user", "9876501234", user1Password, Userrole.LOCAL_USER, null, null),
//                     new User(0, "user2@example.com", "meera_user", "9876512345", user2Password, Userrole.LOCAL_USER, null, null),
//                     new User(0, "officer@example.com", "officer_raj", "9876523456", officerPassword, Userrole.OFFICIAL, null, null),
//                     new User(0, "local.verified@example.com", "verified_sana", "9876534567", verifiedPassword, Userrole.LOCAL_USER, null, null)
//             );

//             userRepository.saveAll(users);
//             System.out.println("✅ Seeded 5 default users into the database.");
//             System.out.println("📝 Default passwords:");
//             System.out.println("   - admin_user: admin123");
//             System.out.println("   - rahul_user: user123");
//             System.out.println("   - meera_user: user123");
//             System.out.println("   - officer_raj: officer123");
//             System.out.println("   - verified_sana: verified123");
//         } else {
//             System.out.println("ℹ️ Users already exist. Skipping seeding.");
//         }
//     }
// }
