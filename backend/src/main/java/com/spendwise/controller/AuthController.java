package com.spendwise.controller;

import com.spendwise.entity.User;
import com.spendwise.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AuthController(UserRepository users, PasswordEncoder encoder){this.users=users;this.encoder=encoder;}

    @PostMapping("/register")
    public Map<String,Object> register(@RequestBody RegisterRequest req, HttpSession session){
        if(req.name()==null||req.name().isBlank()||req.email()==null||req.email().isBlank()||req.password()==null||req.password().length()<8)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Valid name, email and an 8-character password are required");
        if(users.findByEmailIgnoreCase(req.email()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"An account already exists for this email");
        User user=new User();
        user.setName(req.name().trim()); user.setEmail(req.email().trim().toLowerCase()); user.setPassword(encoder.encode(req.password()));
        users.save(user);
        session.setAttribute("userId",user.getId());
        return Map.of("id",user.getId(),"name",user.getName(),"email",user.getEmail(),"currency",user.getCurrency());
    }

    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody LoginRequest req, HttpSession session){
        User user=users.findByEmailIgnoreCase(req.email()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
        if(!encoder.matches(req.password(),user.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        session.setAttribute("userId",user.getId());
        return Map.of("id",user.getId(),"name",user.getName(),"email",user.getEmail(),"currency",user.getCurrency());
    }

    @PostMapping("/logout")
    public Map<String,String> logout(HttpSession session){session.invalidate();return Map.of("message","Logged out");}

    @GetMapping("/me")
    public Object me(HttpSession session){
        Object id=session.getAttribute("userId");
        if(id==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please sign in");
        User user=users.findById((Long)id).orElseThrow();
        return Map.of("id",user.getId(),"name",user.getName(),"email",user.getEmail(),"currency",user.getCurrency());
    }

    public record RegisterRequest(@NotBlank String name,@Email @NotBlank String email,@NotBlank String password){}
    public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
}
