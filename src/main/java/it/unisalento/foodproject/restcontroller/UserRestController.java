package it.unisalento.foodproject.restcontroller;

import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.dto.UserDTO;
import it.unisalento.foodproject.dto.UserListDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import it.unisalento.foodproject.repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;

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
        //Restituisce una lista di User ma devono essere trasformati in UserDTO, dunque serve un ciclo for
        List<User> users = userRepository.findAll();

        for (User user : users) {
            UserDTO userDTO = new UserDTO();
            userDTO.setCf(user.getCf());
            userDTO.setNome(user.getNome());
            userDTO.setCognome(user.getCognome());
            userDTO.setEmail(user.getEmail());
            userDTO.setAge(user.getAge());
            userDTO.setWeight(user.getWeight());
            userDTO.setHeight(user.getHeight());
            userDTO.setSex(user.getSex());
            userDTO.setDaily_calories(user.getDaily_calories());

            list.add(userDTO);
        }

        return usersList;

    }

    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    public UserDTO insert(UserDTO userDTO) {
        User user = new User();
        user.setCf(userDTO.getCf());
        user.setNome(userDTO.getNome());
        user.setCognome(userDTO.getCognome());
        user.setEmail(userDTO.getEmail());
        user.setAge(userDTO.getAge());
        user.setWeight(userDTO.getWeight());
        user.setHeight(userDTO.getHeight());
        user.setSex(userDTO.getSex());
        user.setDaily_calories(userDTO.getDaily_calories());

        userRepository.save(user);

        return userDTO;
    }
}
