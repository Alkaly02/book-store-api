package org.niit.book_tracker.controllers;

import lombok.RequiredArgsConstructor;
import org.niit.book_tracker.dto.user.UserResponseDto;
import org.niit.book_tracker.exception.CustomException;
import org.niit.book_tracker.models.Role;
import org.niit.book_tracker.models.User;
import org.niit.book_tracker.repository.UserRepository;
import org.niit.book_tracker.requests.LoginRequest;
import org.niit.book_tracker.requests.RegisterRequest;
import org.niit.book_tracker.response.ApiResponse;
import org.niit.book_tracker.security.JwtAuthenticationFilter;
import org.niit.book_tracker.security.JwtUtils;
import org.niit.book_tracker.security.SecurityConfig;
import org.niit.book_tracker.service.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${api.prefix}/auth")
@RequiredArgsConstructor
public class AuthController {
//    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityConfig securityConfig;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponseDto>> login(@RequestBody LoginRequest loginRequest) {
        try{
            UserDetails userDetails = authenticationService.loadUserByUsername(loginRequest.getEmail());
            if(!securityConfig.passwordEncoder().matches(loginRequest.getPassword(), userDetails.getPassword())){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<UserResponseDto>("Email ou mot de passe incorrecte", null));
            }
            String token = jwtUtils.generateToken(userDetails);
            User user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(() -> new CustomException("Utilisateur introuvable"));
            UserResponseDto response = new UserResponseDto(
                    user.getEmail(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getRole().name(),
                    token
            );
            return ResponseEntity.ok(new ApiResponse<>("success", response));
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>(e.getMessage(), null));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody RegisterRequest registerRequest) {
        User user = new User();
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(securityConfig.passwordEncoder().encode(registerRequest.getPassword()));
        user.setRole(Role.valueOf("USER"));
        userRepository.save(user);
        return ResponseEntity.ok(user);
    }
}
