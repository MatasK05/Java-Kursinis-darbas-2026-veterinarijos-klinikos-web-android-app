package com.mkam.kursinis.api;

import com.mkam.kursinis.api.dto.LoginRequest;
import com.mkam.kursinis.api.dto.LoginResponse;
import com.mkam.kursinis.api.dto.RegisterRequest;
import com.mkam.kursinis.api.dto.UserResponse;
import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.model.Client;
import com.mkam.kursinis.model.Employee;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService auth = new AuthService();
    private final SessionTokens tokens;

    public AuthController(SessionTokens tokens) {
        this.tokens = tokens;
    }

    //android app is only for owners and caretakers
    @PostMapping("/auth/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        User user = auth.login(request.username(), request.password());
        if (!(user instanceof Client) && !(user instanceof Employee))
            throw new AccessDeniedException("Programėlė skirta gyvūnų savininkams ir prižiūrėtojams. Naudokite darbalaukio programą.");
        return LoginResponse.from(tokens.create(user), user);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(@RequestHeader(name = "Authorization", required = false) String token) {
        tokens.remove(token);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/auth/register")
    public ResponseEntity<LoginResponse> register(@RequestBody RegisterRequest request) {
        Client client = auth.registerOwner(request.toClient());
        return ResponseEntity.status(HttpStatus.CREATED).body(LoginResponse.from(tokens.create(client), client));
    }

    @GetMapping("/me")
    public UserResponse me(@RequestHeader(name = "Authorization", required = false) String token) {
        return UserResponse.from(tokens.currentUser(token));
    }
}
