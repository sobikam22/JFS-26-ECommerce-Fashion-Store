package com.example.books.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class UserController {

    public record RegisterRequest(@NotBlank @Size(max = 50) String username,
                                  @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record UserResponse(String username, String role) {
    }

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public UserController(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    /** Public sign-up. The role is always USER, so nobody can make themselves ADMIN. */
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        if (users.findByUsername(request.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        users.save(new AppUser(request.username(), encoder.encode(request.password()), Role.USER));
        return new UserResponse(request.username(), Role.USER.name());
    }

    @GetMapping("/auth/me")
    public UserResponse me(Authentication auth) {
        AppUser user = users.findByUsername(auth.getName()).orElseThrow();
        return new UserResponse(user.getUsername(), user.getRole().name());
    }

    /** Protected by the URL rule /api/admin/**. */
    @GetMapping("/admin/users")
    public List<UserResponse> allUsers() {
        return users.findAll().stream()
                .map(u -> new UserResponse(u.getUsername(), u.getRole().name()))
                .toList();
    }
}
