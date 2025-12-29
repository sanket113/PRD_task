package com.example.rbac.service;

import com.example.rbac.dto.LoginRequestDto;
import com.example.rbac.dto.LoginResponseDto;
import com.example.rbac.dto.RegisterRequestDto;
import com.example.rbac.entity.User;
import com.example.rbac.repository.UserRepository;
import com.example.rbac.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 🔹 REGISTER
    public void register(RegisterRequestDto request) {

        // check duplicate user
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());

        // ✅ HASH PASSWORD
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // ✅ ASSIGN ROLE
        String requestedRole = request.getRole();
        if (requestedRole == null || requestedRole.isEmpty()) {
            user.setRole("USER"); // Default
        } else {
            String roleUpper = requestedRole.toUpperCase();
            if (!roleUpper.equals("USER") && !roleUpper.equals("MANAGER")) {
                throw new RuntimeException("Invalid role. Allowed: USER, MANAGER");
            }
            user.setRole(roleUpper);
        }

        userRepository.save(user);
    }

    // 🔹 LOGIN
    public LoginResponseDto login(LoginRequestDto request) {
        return authenticateAndGetToken(request.getUsername(), request.getPassword());
    }

    // 🔹 SUPER ADMIN LOGIN
    public LoginResponseDto superAdminLogin(LoginRequestDto request) {
        LoginResponseDto loginResponse = authenticateAndGetToken(request.getUsername(), request.getPassword());
        if (!"ROLE_SUPER_ADMIN".equals(loginResponse.getRole())) {
            throw new RuntimeException("Access Denied: Not a Super Admin");
        }
        return loginResponse;
    }

    private LoginResponseDto authenticateAndGetToken(String username, String password) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        UserDetails user = (UserDetails) auth.getPrincipal();
        String token = jwtService.generateToken(user);
        String role = user.getAuthorities().iterator().next().getAuthority();

        return new LoginResponseDto(token, role);
    }

    // 🔹 CREATE SUPER ADMIN (Internal use)
    public void createSuperAdmin() {
        User admin = userRepository.findByUsername("superadmin").orElse(new User());
        admin.setUsername("superadmin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("SUPER_ADMIN");
        userRepository.save(admin);
        System.out.println("✅ Super Admin updated/created: superadmin / admin123");
    }
}
