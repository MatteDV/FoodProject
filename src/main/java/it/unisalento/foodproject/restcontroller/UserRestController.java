package it.unisalento.foodproject.restcontroller;

import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.dto.UserDTO;
import it.unisalento.foodproject.dto.UserListDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import it.unisalento.foodproject.repositories.UserRepository;
import it.unisalento.foodproject.security.JwtUtilities;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static it.unisalento.foodproject.configuration.SecurityConfig.passwordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtilities jwtUtilities;

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public UserListDTO getAll() {

        UserListDTO usersList = new UserListDTO();
        ArrayList<UserDTO> list = new ArrayList<>();
        usersList.setList(list);
        //Restituisce una lista di User ma devono essere trasformati in UserDTO, dunque serve un ciclo for
        List<User> users = userRepository.findAll();

        for (User user : users) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(user.getId());
            userDTO.setNome(user.getNome());
            userDTO.setCognome(user.getCognome());
            userDTO.setEmail(user.getEmail());
            userDTO.setPassword(null);
            userDTO.setAge(user.getAge());
            userDTO.setWeight(user.getWeight());
            userDTO.setHeight(user.getHeight());
            userDTO.setSex(user.getSex());
            userDTO.setDaily_calories(user.getDaily_calories());

            list.add(userDTO);
        }

        return usersList;

    }

    @RequestMapping(value = "/insert", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public UserDTO insert(@RequestBody UserDTO userDTO) {
        User user = new User();
        user.setId(userDTO.getId());
        user.setNome(userDTO.getNome());
        user.setCognome(userDTO.getCognome());
        user.setEmail(userDTO.getEmail());
        user.setPassword(passwordEncoder().encode(userDTO.getPassword()));
        user.setAge(userDTO.getAge());
        user.setWeight(userDTO.getWeight());
        user.setHeight(userDTO.getHeight());
        user.setSex(userDTO.getSex());
        user.setDaily_calories(userDTO.getDaily_calories());

        userRepository.save(user);

        return userDTO;
    }

    @RequestMapping(value = "/update/{id}", method = RequestMethod.PUT, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDTO> update(@PathVariable String id, @RequestBody UserDTO userDTO) {
        Optional<User> existingUserOptional = userRepository.findById(id);
        if (!existingUserOptional.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        User existingUser = existingUserOptional.get();
        existingUser.setNome(userDTO.getNome());
        existingUser.setCognome(userDTO.getCognome());
        existingUser.setEmail(userDTO.getEmail());
        existingUser.setPassword(passwordEncoder().encode(userDTO.getPassword()));
        existingUser.setAge(userDTO.getAge());
        existingUser.setWeight(userDTO.getWeight());
        existingUser.setHeight(userDTO.getHeight());
        existingUser.setSex(userDTO.getSex());
        existingUser.setDaily_calories(userDTO.getDaily_calories());

        userRepository.save(existingUser);

        return ResponseEntity.ok(userDTO);
    }
}
