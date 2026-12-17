package com.lnct.campus.config;

import com.lnct.campus.entity.Student;
import com.lnct.campus.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Loads users (students and admin) from MySQL for Spring Security. */
@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;

    @Autowired
    public DatabaseUserDetailsService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Student s = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        return new User(s.getEmail(), s.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + s.getRole().name())));
    }
}
