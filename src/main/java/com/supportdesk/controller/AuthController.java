package com.supportdesk.controller;
import com.supportdesk.model.*; import com.supportdesk.repo.UserRepository; import com.supportdesk.security.JwtService; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 public record RegisterRequest(@NotBlank String name,@Email String email,@Size(min=6) String password,Role role){}
 public record LoginRequest(@Email String email,@NotBlank String password){}
 private Map<String,Object> response(AppUser u){return Map.of("token",jwt.generate(u.getEmail()),"user",Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole()));}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
  if(users.findByEmail(r.email()).isPresent())return ResponseEntity.badRequest().body(Map.of("message","Email already registered"));
  AppUser u=new AppUser();u.setName(r.name());u.setEmail(r.email().toLowerCase());u.setPassword(encoder.encode(r.password()));u.setRole(r.role()==null?Role.CUSTOMER:r.role());
  return ResponseEntity.ok(response(users.save(u)));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@RequestBody LoginRequest r){
  AppUser u=users.findByEmail(r.email().toLowerCase()).orElse(null);
  if(u==null||!encoder.matches(r.password(),u.getPassword()))return ResponseEntity.status(401).body(Map.of("message","Invalid email or password"));
  return ResponseEntity.ok(response(u));
 }
}