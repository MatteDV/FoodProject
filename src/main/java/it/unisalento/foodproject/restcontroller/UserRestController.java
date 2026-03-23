package it.unisalento.foodproject.restcontroller;

import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.dto.UserDTO;
import it.unisalento.foodproject.dto.UserListDTO;
import it.unisalento.foodproject.exceptions.UserNotFoundException;
import it.unisalento.foodproject.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static it.unisalento.foodproject.configuration.SecurityConfig.passwordEncoder;


@RestController
@RequestMapping("/api/users")
public class UserRestController {

    @Autowired
    UserRepository userRepository;


    @RequestMapping(value = "/", method = RequestMethod.GET)
    public UserListDTO getAll() {

        UserListDTO usersList = new UserListDTO();
        ArrayList<UserDTO> list = new ArrayList<>();
        usersList.setList(list);
        List<User> users = userRepository.findAll();

        for (User user : users) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(user.getId());
            userDTO.setNome(user.getNome());
            userDTO.setCognome(user.getCognome());
            userDTO.setEmail(user.getEmail());
            //userDTO.setPassword(null);
            userDTO.setPassword(user.getPassword());
            userDTO.setBirthDate(user.getBirthDate());
            userDTO.setWeight(user.getWeight());
            userDTO.setHeight(user.getHeight());
            userDTO.setSex(user.getSex());
            userDTO.setDaily_calories(user.getDaily_calories());

            list.add(userDTO);
        }

        return usersList;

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
        existingUser.setBirthDate(userDTO.getBirthDate());
        existingUser.setWeight(userDTO.getWeight());
        existingUser.setHeight(userDTO.getHeight());
        existingUser.setSex(userDTO.getSex());
        existingUser.setDaily_calories(userDTO.getDaily_calories());

        userRepository.save(existingUser);

        return ResponseEntity.ok(userDTO);
    }


    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable String id) throws UserNotFoundException {
        Optional<User> user = userRepository.findById(id);

        if (user.isEmpty()) {
            throw new UserNotFoundException();
        }
        userRepository.deleteById(id);
    }

    // Ritorna id dall'email (email salvata nel JWT)
    @RequestMapping(value = "/search/{email}", method = RequestMethod.GET)
    public String searchByEmail(@PathVariable String email) throws UserNotFoundException {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException();
        }

        return user.getId();
    }

    
}
