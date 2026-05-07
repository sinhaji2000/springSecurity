package com.example.security.controller;

import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.GrantedAuthoritiesContainer;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.security.config.JwtUtil;
import com.example.security.dto.LoginUserDTO;
import com.example.security.dto.RegisterUserDto;
import com.example.security.entities.Role;
import com.example.security.entities.User;
import com.example.security.service.RegisterService;
import com.example.security.service.UserServiveImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthContoller {
    
    private final UserServiveImpl userService;
    private final RegisterService registerService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterUserDto registerUserDto){

        User user = registerService.registeruser(registerUserDto.getEmail(), registerUserDto.getPassword());
        
        return ResponseEntity.ok(user) ;
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginUserDTO loginUserDTO){
        
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginUserDTO.getEmail(), loginUserDTO.getPassword())
        ) ;


        UserDetails userDetails = userService.loadUserByUsername(loginUserDTO.getEmail()) ;
        Set<Role>role = userDetails.getAuthorities().stream().map(auth -> Role.valueOf(auth.getAuthority())).collect(Collectors.toSet()) ;
        String token = jwtUtil.generateToken(
            userDetails.getUsername(), 
            role
        ) ;
        return ResponseEntity.ok(token);
    }
    
    
}
