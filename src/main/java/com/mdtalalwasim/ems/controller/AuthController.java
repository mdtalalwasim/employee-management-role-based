package com.mdtalalwasim.ems.controller;

import com.mdtalalwasim.ems.dto.AuthRequest;
import com.mdtalalwasim.ems.dto.AuthResponse;
import com.mdtalalwasim.ems.dto.RegisterRequest;
import com.mdtalalwasim.ems.entity.User;
import com.mdtalalwasim.ems.repository.UserRepository;
import com.mdtalalwasim.ems.security.JwtUtil;
import com.mdtalalwasim.ems.security.SecurityConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }




    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest){
        if(userRepository.existsByUsername(registerRequest.getUsername())){
            return ResponseEntity.badRequest().body("Username is already taken!");
        }

        User u = new User();
        u.setUsername(registerRequest.getUsername());
        u.setPassword(passwordEncoder.encode(registerRequest.getPassword()));

        if(registerRequest.getRole() != null && registerRequest.getRole().equalsIgnoreCase("ADMIN")){
            u.setRoles(Collections.singleton("ADMIN"));
        }else{
            u.setRoles(Collections.singleton("USER"));
        }
        userRepository.save(u);
        return ResponseEntity.ok("User registered successfully");

    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
            User user = userRepository.findByUsername(req.getUsername()).orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

            System.out.println("USER INSIDE /login : " + user);

            String token = jwtUtil.generateToken(user.getUsername(), user.getRoles());

            System.out.println("Generated token: " + token);
            return ResponseEntity.ok(new AuthResponse(token));

        } catch (BadCredentialsException ex) {
            return ResponseEntity.badRequest().body("Invalid username or password");
        }

    }

}
