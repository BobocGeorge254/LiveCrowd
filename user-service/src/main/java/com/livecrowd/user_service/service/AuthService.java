package com.livecrowd.user_service.service;

import com.livecrowd.user_service.dto.login.LoginRequest;
import com.livecrowd.user_service.dto.login.LoginResponse;
import com.livecrowd.user_service.dto.login.RefreshRequest;
import com.livecrowd.user_service.dto.register.RegisterRequest;
import com.livecrowd.user_service.dto.RoleResponse;
import com.livecrowd.user_service.dto.UserResponse;
import com.livecrowd.user_service.exception.UserAlreadyExistsException;
import com.livecrowd.user_service.model.Role;
import com.livecrowd.user_service.model.UserEntity;
import com.livecrowd.user_service.repository.RoleRepository;
import com.livecrowd.user_service.repository.UserRepository;
import com.livecrowd.user_service.security.jwt.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername()) ||
                userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Username or email already exists");
        }

        List<Role> roles = getRolesFromRequest(request.getRoles());

        UserEntity user = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .roles(roles)
                .isVerified(false)
                .isActive(true)
                .build();

        try {
            UserEntity savedUser = userRepository.save(user);
            log.info("User registered: {}", savedUser.getUsername());
            return mapToResponse(savedUser);
        }
        catch (Exception e) {
            log.error("Error saving user: {}", e.getMessage(), e);
            throw new RuntimeException("Database error while saving user");
        }
    }

    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = jwtUtils.generateAccessToken(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(authentication);
        return new LoginResponse(accessToken, refreshToken, authentication.getName());
    }

    public LoginResponse refreshAccessToken(RefreshRequest request) {

        if (!jwtUtils.validateToken(request.getRefreshToken())) {
            throw new RuntimeException("Invalid or expired refresh token");
        }

        String username = jwtUtils.getUsernameFromToken(request.getRefreshToken());

        UserDetails userDetails = loadUserByUsername(username);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        String newAccessToken = jwtUtils.generateAccessToken(authentication);

        return new LoginResponse(newAccessToken, request.getRefreshToken(), username);
    }



    //==============================HELPERS=====================================

    private List<Role> getRolesFromRequest(List<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            Role defaultRole = roleRepository.findByName(Role.PARTICIPANT)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(Role.PARTICIPANT).build()));
            return List.of(defaultRole);
        }

        return roleNames.stream()
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + name)))
                .collect(Collectors.toList());
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        UserEntity user =  userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail).
                orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));
        return new User(user.getUsername(), user.getPassword(), mapRolesToAuthorities(user.getRoles()));
    }

    private Collection<GrantedAuthority> mapRolesToAuthorities(List<Role> roles) {
        return roles.stream().map(role -> new SimpleGrantedAuthority(role.getName())).collect(Collectors.toList());
    }

    private UserResponse mapToResponse(UserEntity user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setRoles(user.getRoles().stream()
                .map(this::mapRoleToResponse)
                .collect(Collectors.toList()));
        response.setVerified(user.isVerified());
        response.setActive(user.isActive());
        return response;
    }

    private RoleResponse mapRoleToResponse(Role role) {
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setName(role.getName());
        return response;
    }

}
