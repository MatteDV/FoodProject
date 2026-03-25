package it.unisalento.foodproject.restcontroller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import it.unisalento.foodproject.domain.ConsumedFood;
import it.unisalento.foodproject.domain.Food;
import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.dto.ConsumedFoodDTO;
import it.unisalento.foodproject.dto.ConsumedFoodListDTO;
import it.unisalento.foodproject.dto.FoodDTO;
import it.unisalento.foodproject.dto.FoodListDTO;
import it.unisalento.foodproject.exceptions.HistoryNotFoundException;
import it.unisalento.foodproject.exceptions.UserNotFoundException;
import it.unisalento.foodproject.repositories.ConsumedFoodRepository;
import it.unisalento.foodproject.repositories.UserRepository;

@RestController
@RequestMapping("/api/history")

public class ConsumedFoodRestController {

    @Autowired
    ConsumedFoodRepository consumedFoodRepository;
    @Autowired
    UserRepository userRepository;


    @RequestMapping(value = "/{userId}/{consumptionDate}", method = RequestMethod.GET)
    public ConsumedFoodListDTO getConsumedFoodsByUserIdAndConsumptionDate(@PathVariable String userId, @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate consumptionDate) throws UserNotFoundException, HistoryNotFoundException {

        if(consumptionDate == null) {
            //date = LocalDate.now();
            throw new IllegalArgumentException("Date cannot be null or empty");
        }
        if(userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        
        Optional<User> existingUserOptional = userRepository.findById(userId);
        if (!existingUserOptional.isPresent()) {
            throw new UserNotFoundException();
        }

        ConsumedFoodListDTO foodList = new ConsumedFoodListDTO();
        ArrayList<ConsumedFoodDTO> list = new ArrayList<>();
        foodList.setList(list);
        List<ConsumedFood> consumedFoods = consumedFoodRepository.findByUserIdAndConsumptionDate(userId, consumptionDate);
        if (consumedFoods == null || consumedFoods.isEmpty()) {
            throw new HistoryNotFoundException();
        }

        for (ConsumedFood consumedFood : consumedFoods) {
            ConsumedFoodDTO consumedFoodDTO = new ConsumedFoodDTO();
            consumedFoodDTO.setId(consumedFood.getId());
            consumedFoodDTO.setUserId(consumedFood.getUserId());
            consumedFoodDTO.setFoodId(consumedFood.getFoodId());
            consumedFoodDTO.setConsumptionDate(consumedFood.getConsumptionDate());
            consumedFoodDTO.setConsumptionTime(consumedFood.getConsumptionTime());

            list.add(consumedFoodDTO);
        }

        return foodList;
    }


    @RequestMapping(value = "/add/{userId}/{foodId}", method = RequestMethod.POST)
    public ResponseEntity<ConsumedFoodDTO> addConsumedFood(@PathVariable String userId, @PathVariable String foodId) throws UserNotFoundException {
        if(userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if(foodId == null || foodId.isEmpty()) {
            throw new IllegalArgumentException("Food ID cannot be null or empty");
        }

        Optional<User> existingUserOptional = userRepository.findById(userId);
        if (!existingUserOptional.isPresent()) {
            throw new UserNotFoundException();
        }

        ConsumedFood consumedFood = new ConsumedFood();
        consumedFood.setUserId(userId);
        consumedFood.setFoodId(foodId);
        consumedFood.setConsumptionDate(LocalDate.now());
        consumedFood.setConsumptionTime(LocalTime.now());

        ConsumedFood savedConsumedFood = consumedFoodRepository.save(consumedFood);

        ConsumedFoodDTO consumedFoodDTO = new ConsumedFoodDTO();
        consumedFoodDTO.setId(savedConsumedFood.getId());
        consumedFoodDTO.setUserId(savedConsumedFood.getUserId());
        consumedFoodDTO.setFoodId(savedConsumedFood.getFoodId());
        consumedFoodDTO.setConsumptionDate(savedConsumedFood.getConsumptionDate());
        consumedFoodDTO.setConsumptionTime(savedConsumedFood.getConsumptionTime());

        return ResponseEntity.ok(consumedFoodDTO);
    }


    @RequestMapping(value = "/delete/{consumedFoodId}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteConsumedFood(@PathVariable String consumedFoodId) {
        if(consumedFoodId == null || consumedFoodId.isEmpty()) {
            throw new IllegalArgumentException("Consumed Food ID cannot be null or empty");
        }

        Optional<ConsumedFood> existingConsumedFoodOptional = consumedFoodRepository.findById(consumedFoodId);
        if (!existingConsumedFoodOptional.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        consumedFoodRepository.deleteById(consumedFoodId);
        return ResponseEntity.noContent().build();
    }

    
    @RequestMapping(value = "/update/{consumedFoodId}", method = RequestMethod.PUT)
    public ResponseEntity<ConsumedFoodDTO> updateConsumedFood(@PathVariable String consumedFoodId, @RequestBody ConsumedFoodDTO consumedFoodDTO) {
        
        Optional<ConsumedFood> existingConsumedFoodOptional = consumedFoodRepository.findById(consumedFoodId);
        if (!existingConsumedFoodOptional.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        ConsumedFood existingConsumedFood = existingConsumedFoodOptional.get();

        if (consumedFoodDTO.getUserId() != null && !consumedFoodDTO.getUserId().trim().isEmpty()) {
            existingConsumedFood.setUserId(consumedFoodDTO.getUserId());
        }
        if (consumedFoodDTO.getFoodId() != null && !consumedFoodDTO.getFoodId().trim().isEmpty()) {
            existingConsumedFood.setFoodId(consumedFoodDTO.getFoodId());
        }
        if (consumedFoodDTO.getConsumptionDate() != null) {
            existingConsumedFood.setConsumptionDate(consumedFoodDTO.getConsumptionDate());
        }
        if (consumedFoodDTO.getConsumptionTime() != null) {
            existingConsumedFood.setConsumptionTime(consumedFoodDTO.getConsumptionTime());
        }

        ConsumedFood updatedConsumedFood = consumedFoodRepository.save(existingConsumedFood);

        ConsumedFoodDTO responseDTO = new ConsumedFoodDTO();
        responseDTO.setId(updatedConsumedFood.getId());
        responseDTO.setUserId(updatedConsumedFood.getUserId());
        responseDTO.setFoodId(updatedConsumedFood.getFoodId());
        responseDTO.setConsumptionDate(updatedConsumedFood.getConsumptionDate());
        responseDTO.setConsumptionTime(updatedConsumedFood.getConsumptionTime());

        return ResponseEntity.ok(responseDTO);
    }


    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ConsumedFoodListDTO getAllConsumedFoods() {
        ConsumedFoodListDTO foodList = new ConsumedFoodListDTO();
        ArrayList<ConsumedFoodDTO> list = new ArrayList<>();
        foodList.setList(list);
        List<ConsumedFood> consumedFoods = consumedFoodRepository.findAll();

        for (ConsumedFood consumedFood : consumedFoods) {
            ConsumedFoodDTO consumedFoodDTO = new ConsumedFoodDTO();
            consumedFoodDTO.setId(consumedFood.getId());
            consumedFoodDTO.setUserId(consumedFood.getUserId());
            consumedFoodDTO.setFoodId(consumedFood.getFoodId());
            consumedFoodDTO.setConsumptionDate(consumedFood.getConsumptionDate());
            consumedFoodDTO.setConsumptionTime(consumedFood.getConsumptionTime());

            list.add(consumedFoodDTO);
        }

        return foodList;
    }

}
