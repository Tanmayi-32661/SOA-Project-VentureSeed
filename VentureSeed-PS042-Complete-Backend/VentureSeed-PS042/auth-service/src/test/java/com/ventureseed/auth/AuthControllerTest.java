package com.ventureseed.auth;

import com.ventureseed.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

class AuthControllerTest {
    private UserRepository users; private BCryptPasswordEncoder encoder; private JwtService jwt; private AuthController controller;
    @BeforeEach void setup(){users=mock(UserRepository.class);encoder=new BCryptPasswordEncoder();jwt=new JwtService("test-auth-secret-with-more-than-32-characters",60_000);controller=new AuthController(users,jwt,encoder);}
    @Test void duplicateRegistrationReturnsConflict(){when(users.existsByEmail("person@example.test")).thenReturn(true);var result=controller.register(new AuthController.RegisterRequest("person@example.test","password123","Person","1234567890","BACKER"));assertEquals(HttpStatus.CONFLICT,result.getStatusCode());verify(users,never()).save(any());}
    @Test void registrationStoresBCryptHash(){when(users.existsByEmail("person@example.test")).thenReturn(false);when(users.save(any())).thenAnswer(i->{User u=i.getArgument(0);u.setId(15L);return u;});var result=controller.register(new AuthController.RegisterRequest("person@example.test","password123","Person","1234567890","CREATOR"));assertEquals(HttpStatus.CREATED,result.getStatusCode());ArgumentCaptor<User> saved=ArgumentCaptor.forClass(User.class);verify(users).save(saved.capture());assertNotEquals("password123",saved.getValue().getPassword());assertTrue(encoder.matches("password123",saved.getValue().getPassword()));assertEquals("CREATOR",saved.getValue().getRole());}
    @Test void invalidPasswordIsRejected(){User u=user();when(users.findByEmail(u.getEmail())).thenReturn(Optional.of(u));var result=controller.login(new AuthController.LoginRequest(u.getEmail(),"wrong-password"));assertEquals(HttpStatus.UNAUTHORIZED,result.getStatusCode());}
    @Test void loginReturnsSignedTokenAndNeverReturnsPassword(){User u=user();when(users.findByEmail(u.getEmail())).thenReturn(Optional.of(u));ResponseEntity<?> result=controller.login(new AuthController.LoginRequest(u.getEmail(),"password123"));assertEquals(HttpStatus.OK,result.getStatusCode());Map<?,?> body=(Map<?,?>)result.getBody();assertNotNull(jwt.parse((String)body.get("access_token")));Map<?,?> publicUser=(Map<?,?>)body.get("user");assertFalse(publicUser.containsKey("password"));assertFalse(publicUser.containsKey("passwordHash"));}
    private User user(){User u=new User();u.setId(5L);u.setEmail("person@example.test");u.setPassword(encoder.encode("password123"));u.setFullName("Person");u.setRole("BACKER");return u;}
}
