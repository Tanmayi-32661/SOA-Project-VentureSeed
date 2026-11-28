package com.ventureseed.auth;
import com.ventureseed.security.JwtService;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import com.fasterxml.jackson.annotation.JsonAlias;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/auth")
public class AuthController {
    private final UserRepository repo;
    private final JwtService jwt;
    private final BCryptPasswordEncoder encoder;

    public AuthController(UserRepository repo, JwtService jwt, BCryptPasswordEncoder encoder){this.repo=repo;this.jwt=jwt;this.encoder=encoder;}

    public record RegisterRequest(@Email @NotBlank String email,@NotBlank @Size(min=8) String password,
                                   @JsonAlias({"name", "full_name"}) @NotBlank String fullName,
                                   @NotBlank @Pattern(regexp="^[0-9]{10}$", message="Phone must contain exactly 10 digits") String phone,
                                   String role){}
    public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
        String normalizedEmail=r.email().trim().toLowerCase();
        if(repo.existsByEmail(normalizedEmail)) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Email already registered"));
        String role = "CREATOR".equalsIgnoreCase(r.role()) ? "CREATOR" : "BACKER";
        User u=new User(); u.setEmail(normalizedEmail); u.setPassword(encoder.encode(r.password()));
        u.setFullName(r.fullName()); u.setPhone(r.phone()); u.setRole(role); repo.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Registration successful","userId",u.getId()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest r){
        User u=repo.findByEmail(r.email().trim().toLowerCase()).orElse(null);
        if(u==null || !encoder.matches(r.password(),u.getPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Invalid email or password"));
        String token=jwt.generate(u.getId(),u.getEmail(),u.getRole());
        return ResponseEntity.ok(Map.of("access_token",token,"token_type","Bearer",
                "user",Map.of("id",u.getId(),"email",u.getEmail(),"full_name",u.getFullName(),"phone",u.getPhone()==null?"":u.getPhone(),"account_type",u.getRole())));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(org.springframework.security.core.Authentication authentication){
        String id=authentication.getName();
        return repo.findById(Long.valueOf(id)).map(u->ResponseEntity.ok(Map.of(
            "id",u.getId(),"email",u.getEmail(),"full_name",u.getFullName(),"phone",u.getPhone()==null?"":u.getPhone(),"account_type",u.getRole()
        ))).orElseGet(()->ResponseEntity.notFound().build());
    }
}
