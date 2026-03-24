package it.unisalento.foodproject.restcontroller;

import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.dto.AuthenticationResponseDTO;
import it.unisalento.foodproject.dto.LoginDTO;
import it.unisalento.foodproject.dto.UserDTO;
import it.unisalento.foodproject.repositories.UserRepository;
import it.unisalento.foodproject.security.JwtUtilities;
import it.unisalento.foodproject.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import static it.unisalento.foodproject.configuration.SecurityConfig.passwordEncoder;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserLogin {

    @Autowired
    UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtilities jwtUtilities;

    @Autowired
    private UserService userService;

    // NO JWT RICHIESTO
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ResponseEntity<?> createAuthenticationToken(@RequestBody LoginDTO loginDTO) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getEmail(),
                        loginDTO.getPassword()
                )
        );
        User user = userRepository.findByEmail(authentication.getName());
        if(user == null) {
            throw new UsernameNotFoundException(loginDTO.getEmail());
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
        final String jwt = jwtUtilities.generateToken(user.getEmail());
        return ResponseEntity.ok(new AuthenticationResponseDTO(jwt));

    }

    // NO JWT RICHIESTO
    @RequestMapping(value = "/register", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public UserDTO insert(@RequestBody UserDTO userDTO) {
        if(userRepository.findByEmail(userDTO.getEmail()) != null) {
            throw new RuntimeException("Questa email è già registrata!");
        }

        User user = new User();
        user.setNome(userDTO.getNome());
        user.setCognome(userDTO.getCognome());
        user.setEmail(userDTO.getEmail());
        user.setPassword(passwordEncoder().encode(userDTO.getPassword()));
        user.setBirthDate(userDTO.getBirthDate());
        user.setWeight(userDTO.getWeight());
        user.setHeight(userDTO.getHeight());
        user.setGender(userDTO.getGender());
        user.setActivityLevel(userDTO.getActivityLevel());

        User savedUser = userRepository.save(user);

        // Calcola le calorie in automatico se sono presenti i dati fisici
        if (savedUser.getBirthDate() != null && savedUser.getWeight() > 0 && savedUser.getHeight() > 0 && savedUser.getActivityLevel() > 0) {
            userService.calculateDailyCalories(savedUser.getEmail());
            savedUser = userRepository.findById(savedUser.getId()).get(); // Recupera il dato calcolato
        }

        userDTO.setId(savedUser.getId());
        userDTO.setDailyCalories(savedUser.getDailyCalories());
        userDTO.setPassword(null); // Evita di rimandare la password in chiaro nel JSON di risposta

        return userDTO;
    }
    
}
