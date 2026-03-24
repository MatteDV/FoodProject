package it.unisalento.foodproject.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import it.unisalento.foodproject.service.FoodRecognitionService;

@RestController
@RequestMapping("/api/model")
public class RecognitionRestController {

    @Autowired
    private FoodRecognitionService foodRecognitionService;

    @PostMapping("/predict")
    public ResponseEntity<String> predictFoodImage(@RequestParam("file") MultipartFile file) {
        try {
            String predictedFood = foodRecognitionService.recognizeFood(file);
            return ResponseEntity.ok("Il cibo riconosciuto è: " + predictedFood);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                     .body("Errore durante il riconoscimento: " + e.getMessage());
        }
    }
    
}





