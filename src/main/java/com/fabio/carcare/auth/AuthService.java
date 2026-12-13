package com.fabio.carcare.auth;

import com.fabio.carcare.user.AppUser;
import com.fabio.carcare.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fabio.carcare.security.TokenService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final TokenService  tokenService;

    public AuthService(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.tokenService = tokenService;
    }

    public AppUser registerUser(RegisterRequest request){

        if(userRepository.existsByEmail(request.email())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        AppUser user = new AppUser(request.email(), bCryptPasswordEncoder.encode(request.password()));

        return userRepository.save(user);
    }

    public String loginUser(LoginRequest request){

        AppUser user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException( HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!bCryptPasswordEncoder.matches(request.password(), user.getPassword_hash())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
        }

        return tokenService.generate(user);
    }
}
