package it.unisalento.foodproject.restcontroller;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import it.unisalento.foodproject.domain.Food;
import it.unisalento.foodproject.dto.FoodDTO;
import it.unisalento.foodproject.dto.FoodListDTO;
import it.unisalento.foodproject.repositories.FoodRepository;
import it.unisalento.foodproject.service.FoodRecognitionService;
import it.unisalento.foodproject.exceptions.FoodNotFoundException;

@RestController
@RequestMapping("/api/foods")

public class FoodRestController {

    @Autowired
    FoodRepository foodRepository;

    // Carica csv valori nutrizionali
    @PostConstruct
    public void loadCsvDataToDatabase() {
        // Controlla se è vuoto (mai caricato)
        if (foodRepository.count() == 0) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(
                    new ClassPathResource("nutrition.csv").getInputStream()))) {
                String line;
                boolean isFirstLine = true;
                List<Food> foods = new ArrayList<>();
                
                while ((line = br.readLine()) != null) {
                    if (isFirstLine) {
                        isFirstLine = false;
                        continue; // Salta prima riga (header)
                    }
                    // Ignora simboli
                    String[] values = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    if (values.length >= 9) {
                        // Rimuove doppi apici e spazi vuoti per ogni campo
                        for (int i = 0; i < values.length; i++) {
                            values[i] = values[i].replace("\"", "").trim();
                        }
                        Food food = new Food();
                        food.setName(values[0]);
                        food.setWeight(values[1]);
                        food.setCalories((int) Double.parseDouble(values[2]));
                        food.setProtein(Double.parseDouble(values[3]));
                        food.setCarboHydrates(Double.parseDouble(values[4]));
                        food.setFats(Double.parseDouble(values[5]));
                        food.setFiber(Double.parseDouble(values[6]));
                        food.setSugars(Double.parseDouble(values[7]));
                        food.setSodium(Double.parseDouble(values[8]));
                        foods.add(food);
                    }
                }
                foodRepository.saveAll(foods);
            } catch (Exception e) {
                System.err.println("Errore nel caricamento del file CSV: " + e.getMessage());
            }
        }
    }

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

    @RequestMapping(value = "/searchId/{id}", method = RequestMethod.GET)
    public FoodDTO getFoodById(@PathVariable String id) {
        Optional<Food> foodOptional = foodRepository.findById(id);
        if (foodOptional.isPresent()) {
            Food food = foodOptional.get();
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
            return foodDTO;
        } else {
            return null;
        }
    }

    @RequestMapping(value = "/search/{name}/{weight}", method = RequestMethod.GET)
    public FoodDTO getFoodByNameAndWeight(@PathVariable String name, @PathVariable String weight) throws FoodNotFoundException {
        FoodDTO food = new FoodDTO();
        Optional<Food> foodOptional = foodRepository.findByNameAndWeight(name, weight);
        if (!foodOptional.isPresent()) {
            throw new FoodNotFoundException();
        }
        Food foundFood = foodOptional.get();
        food.setId(foundFood.getId());
        food.setName(foundFood.getName());
        food.setWeight(foundFood.getWeight());
        food.setCalories(foundFood.getCalories());
        food.setProtein(foundFood.getProtein());
        food.setCarbohydrates(foundFood.getCarbohydrates());
        food.setFats(foundFood.getFats());
        food.setFiber(foundFood.getFiber());
        food.setSugars(foundFood.getSugars());
        food.setSodium(foundFood.getSodium());
        return food;
    }



}
