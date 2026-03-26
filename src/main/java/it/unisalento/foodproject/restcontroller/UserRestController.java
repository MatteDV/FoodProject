package it.unisalento.foodproject.restcontroller;

import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.dto.UserDTO;
import it.unisalento.foodproject.dto.UserListDTO;
import it.unisalento.foodproject.exceptions.UserNotFoundException;
import it.unisalento.foodproject.repositories.UserRepository;
import it.unisalento.foodproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static it.unisalento.foodproject.configuration.SecurityConfig.passwordEncoder;


@RestController
@RequestMapping("/api/users")
public class UserRestController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserService userService;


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
            userDTO.setGender(user.getGender());
            userDTO.setActivityLevel(user.getActivityLevel());
            userDTO.setDailyCalories(user.getDailyCalories());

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
        
        boolean infoChanged = false;

        // Aggiorna solo i campi effettivamente inviati
        if (userDTO.getNome() != null && !userDTO.getNome().trim().isEmpty()) {
            existingUser.setNome(userDTO.getNome());
        }
        if (userDTO.getCognome() != null && !userDTO.getCognome().trim().isEmpty()) {
            existingUser.setCognome(userDTO.getCognome());
        }
        if (userDTO.getEmail() != null && !userDTO.getEmail().trim().isEmpty()) {
            existingUser.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPassword() != null && !userDTO.getPassword().trim().isEmpty()) {
            existingUser.setPassword(passwordEncoder().encode(userDTO.getPassword()));
        }
        if (userDTO.getBirthDate() != null) {
            existingUser.setBirthDate(userDTO.getBirthDate());
            infoChanged = true;
        }
        if (userDTO.getWeight() > 0) {
            existingUser.setWeight(userDTO.getWeight());
            infoChanged = true;
        }
        if (userDTO.getHeight() > 0) {
            existingUser.setHeight(userDTO.getHeight());
            infoChanged = true;
        }
        if (userDTO.getGender() != null && !userDTO.getGender().trim().isEmpty()) {
            existingUser.setGender(userDTO.getGender());
            infoChanged = true;
        }
        if (userDTO.getActivityLevel() > 0) {
            existingUser.setActivityLevel(userDTO.getActivityLevel());
            infoChanged = true;
        }
        if (userDTO.getDailyCalories() > 0) {
            existingUser.setDailyCalories(userDTO.getDailyCalories());
        }

        User updatedUser = userRepository.save(existingUser);

        // Ricalcola in automatico le calorie se sono cambiati peso, altezza, età, sesso o livello di attività
        if (infoChanged) {
            userService.calculateDailyCalories(updatedUser.getEmail());
            updatedUser = userRepository.findById(updatedUser.getId()).get(); // Ricarica con i nuovi dati calcolati
        }

        // Costruisci il DTO di risposta evitando di mostrare la password
        UserDTO updatedUserDTO = new UserDTO();
        updatedUserDTO.setId(updatedUser.getId());
        updatedUserDTO.setNome(updatedUser.getNome());
        updatedUserDTO.setCognome(updatedUser.getCognome());
        updatedUserDTO.setEmail(updatedUser.getEmail());
        updatedUserDTO.setPassword(null);
        updatedUserDTO.setBirthDate(updatedUser.getBirthDate());
        updatedUserDTO.setWeight(updatedUser.getWeight());
        updatedUserDTO.setHeight(updatedUser.getHeight());
        updatedUserDTO.setGender(updatedUser.getGender());
        updatedUserDTO.setActivityLevel(updatedUser.getActivityLevel());
        updatedUserDTO.setDailyCalories(updatedUser.getDailyCalories());

        return ResponseEntity.ok(updatedUserDTO);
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
    public UserDTO searchByEmail(@PathVariable String email) throws UserNotFoundException {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException();
        }

        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setNome(user.getNome());
        userDTO.setCognome(user.getCognome());
        userDTO.setEmail(user.getEmail());
        userDTO.setPassword(null);
        userDTO.setBirthDate(user.getBirthDate());
        userDTO.setWeight(user.getWeight());
        userDTO.setHeight(user.getHeight());
        userDTO.setGender(user.getGender());
        userDTO.setActivityLevel(user.getActivityLevel());
        userDTO.setDailyCalories(user.getDailyCalories());

        return userDTO;

        
    }

    @RequestMapping(value = "/daily-progress/{email}/{date}", method = RequestMethod.GET)
    public Map<String, Double> getDailyProgress(@PathVariable String email, @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate date) {
        return userService.getDailyProgress(email, date);
    }
    
}
