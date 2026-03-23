package it.unisalento.foodproject.restcontroller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import it.unisalento.foodproject.domain.Food;
import it.unisalento.foodproject.dto.FoodDTO;
import it.unisalento.foodproject.dto.FoodListDTO;
import it.unisalento.foodproject.repositories.FoodRepository;

@RestController
@RequestMapping("/api/foods")

public class FoodRestController {

    @Autowired
    FoodRepository foodRepository;

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public FoodListDTO getAllFoods() {
        FoodListDTO foodList = new FoodListDTO();
        ArrayList<FoodDTO> list = new ArrayList<>();
        foodList.setList(list);
        List<Food> foods = foodRepository.findAll();

        for (Food food : foods) {
            FoodDTO foodDTO = new FoodDTO();
            foodDTO.setId(food.getId());
            foodDTO.setName(food.getName());
            foodDTO.setWeight(food.getWeight());
            foodDTO.setCalories(food.getCalories());
            foodDTO.setProtein(food.getProtein());
            foodDTO.setCarbohydrates(food.getCarbohydrates());
            foodDTO.setFats(food.getFats());
            foodDTO.setFiber(food.getFiber());
            foodDTO.setSugars(food.getSugars());
            foodDTO.setSodium(food.getSodium());

            list.add(foodDTO);
        }

        return foodList;
    }

    @RequestMapping(value = "/search/{name}", method = RequestMethod.GET)
    public FoodListDTO getFoodsByName(@PathVariable String name) {
        FoodListDTO foodList = new FoodListDTO();
        ArrayList<FoodDTO> list = new ArrayList<>();
        foodList.setList(list);
        List<Food> foods = foodRepository.findByName(name);

        for (Food food : foods) {
            FoodDTO foodDTO = new FoodDTO();
            foodDTO.setId(food.getId());
            foodDTO.setName(food.getName());
            foodDTO.setWeight(food.getWeight());
            foodDTO.setCalories(food.getCalories());
            foodDTO.setProtein(food.getProtein());
            foodDTO.setCarbohydrates(food.getCarbohydrates());
            foodDTO.setFats(food.getFats());
            foodDTO.setFiber(food.getFiber());
            foodDTO.setSugars(food.getSugars());
            foodDTO.setSodium(food.getSodium());

            list.add(foodDTO);
        }

        return foodList;
    }

}
