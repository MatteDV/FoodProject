package it.unisalento.foodproject.restcontroller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import it.unisalento.foodproject.domain.Food;
import it.unisalento.foodproject.dto.FoodDTO;
import it.unisalento.foodproject.repositories.FoodRepository;
import it.unisalento.foodproject.service.FoodRecognitionService;
import it.unisalento.foodproject.exceptions.FoodNotRecognizedException;


@RestController
@RequestMapping("/api/model")
public class RecognitionRestController {

    @Autowired
    private FoodRecognitionService foodRecognitionService;

    // SINGOLO MESSAGGIO
    /*
    @PostMapping("/predict")
    public ResponseEntity<String> predictFoodImage(@RequestParam("file") MultipartFile file) {
        try {
            String predictedFood = foodRecognitionService.recognizeFood(file);
            return ResponseEntity.ok("Il cibo riconosciuto è: " + predictedFood);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Errore durante il riconoscimento: " + e.getMessage());
        }
    }*/

    // LISTA 
    @Autowired
    private FoodRepository foodRepository;

    /*
    @PostMapping("/predict")
    public ResponseEntity<String> predictFoodImage(@RequestParam("file") MultipartFile file) {
        try {
            String predictedFood = foodRecognitionService.recognizeFood(file);
            List<Food> foods = foodRepository.findByName(predictedFood);
            
            if (foods != null && !foods.isEmpty()) {
                StringBuilder response = new StringBuilder("Il cibo riconosciuto è: " + predictedFood + "\n\nValori nutrizionali trovati:\n");
                for (Food foodInfo : foods) {
                    response.append(String.format(
                            "- Porzione (%s):\n  Calorie: %d kcal\n  Proteine: %.2f g\n  Carboidrati: %.2f g\n  Grassi: %.2f g\n\n",
                            foodInfo.getWeight(), foodInfo.getCalories(), 
                            foodInfo.getProtein(), foodInfo.getCarbohydrates(), foodInfo.getFats()));
                }
                return ResponseEntity.ok(response.toString().trim());
            } else {
                return ResponseEntity.ok("Errore nel recupero delle informazioni nutrizionali");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Errore durante il riconoscimento: " + e.getMessage());
        }
    }*/

    @PostMapping("/predict")
    public ResponseEntity<?> predictFoodImage(@RequestParam("file") MultipartFile file) {
        try {
            String predictedFood = foodRecognitionService.recognizeFood(file);
            List<Food> foods = foodRepository.findByName(predictedFood);
            
            Map<String, Object> response = new HashMap<>();
            response.put("predictedFood", predictedFood);
            
            if (foods != null && !foods.isEmpty()) {
                List<FoodDTO> foodDTOs = new ArrayList<>();
                for (Food foodInfo : foods) {
                    FoodDTO dto = new FoodDTO();
                    dto.setId(foodInfo.getId());
                    dto.setName(foodInfo.getName());
                    dto.setWeight(foodInfo.getWeight());
                    dto.setCalories(foodInfo.getCalories());
                    dto.setProtein(foodInfo.getProtein());
                    dto.setCarbohydrates(foodInfo.getCarbohydrates());
                    dto.setFats(foodInfo.getFats());
                    dto.setFiber(foodInfo.getFiber());
                    dto.setSugars(foodInfo.getSugars());
                    dto.setSodium(foodInfo.getSodium());
                    foodDTOs.add(dto);
                }
                response.put("nutritionalInformation", foodDTOs);
            } else {
                response.put("nutritionalInformation", new ArrayList<>());
                response.put("message", "Informazioni nutrizionali non presenti nel database");
            }
            
            return ResponseEntity.ok(response);
        } catch (FoodNotRecognizedException e) {
            // L'immagine non contiene un cibo riconoscibile con confidenza sufficiente
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "FOOD_NOT_RECOGNIZED");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("confidence", String.format("%.1f%%", e.getConfidence() * 100));
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Errore durante il riconoscimento: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
