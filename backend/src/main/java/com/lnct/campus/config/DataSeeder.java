package com.lnct.campus.config;

import com.lnct.campus.entity.Category;
import com.lnct.campus.entity.Role;
import com.lnct.campus.entity.Staff;
import com.lnct.campus.entity.Student;
import com.lnct.campus.repository.CategoryRepository;
import com.lnct.campus.repository.StaffRepository;
import com.lnct.campus.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** Inserts the admin account, default categories and sample maintenance staff on first start. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Autowired
    public DataSeeder(StudentRepository studentRepository, CategoryRepository categoryRepository,
                      StaffRepository staffRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.categoryRepository = categoryRepository;
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!studentRepository.existsByEmailIgnoreCase(adminEmail)) {
            Student admin = new Student();
            admin.setName("Campus Administrator");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setDepartment("Administration");
            studentRepository.save(admin);
        }

        if (categoryRepository.count() == 0) {
            categoryRepository.saveAll(List.of(
                    new Category("Classroom Equipment", "Damaged benches, projectors, boards, fans"),
                    new Category("Wi-Fi / Network", "Connectivity and internet issues"),
                    new Category("Cleanliness / Washroom", "Unclean washrooms, classrooms, corridors"),
                    new Category("Electricity", "Power cuts, faulty switches, lighting"),
                    new Category("Water Supply", "Drinking water and water shortage"),
                    new Category("Other", "Any other campus issue")));
        }

        if (staffRepository.count() == 0) {
            staffRepository.saveAll(List.of(
                    new Staff("Ramesh Verma", "9876543210", "Electrician"),
                    new Staff("Suresh Patel", "9876543211", "Plumber"),
                    new Staff("Anil Sharma", "9876543212", "Network Technician"),
                    new Staff("Meena Bai", "9876543213", "Housekeeping"),
                    new Staff("Dinesh Yadav", "9876543214", "Carpenter / Equipment")));
        }
    }
}
