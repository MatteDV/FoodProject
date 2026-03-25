package it.unisalento.foodproject.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.domain.ConsumedFood;
import it.unisalento.foodproject.domain.Food;
import it.unisalento.foodproject.repositories.ConsumedFoodRepository;
import it.unisalento.foodproject.repositories.UserRepository;
import it.unisalento.foodproject.repositories.FoodRepository;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    ConsumedFoodRepository consumedFoodRepository;

    @Autowired
    private FoodRepository foodRepository;

    // Equazione di Harris-Benedict per il fabbisogno calorico basale (BMR)
    public void calculateDailyCalories(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("Utente non trovato");
        }

        int age = Period.between(user.getBirthDate(), LocalDate.now()).getYears();

        double bmr;
        if ("M".equalsIgnoreCase(user.getGender())) {
            bmr = (10 * user.getWeight()) + (6.25 * user.getHeight()) - (5 * age) + 5;
        } else {
            bmr = (10 * user.getWeight()) + (6.25 * user.getHeight()) - (5 * age) - 161;
        }

        // Calcolo del TDEE (Total Daily Energy Expenditure)
        double tdee = bmr * user.getActivityLevel();

        user.setDailyCalories((int) Math.round(tdee));
        userRepository.save(user);
    }

    // Metodo per calorie da assumere e consumate in una giornata
    public Map<String, Double> getDailyProgress(String email, LocalDate date) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("Utente non trovato");
        }

        double dailyNeeds = user.getDailyCalories();

        List<ConsumedFood> consumedFoods = consumedFoodRepository.findByUserIdAndConsumptionDate(user.getId(), date);

        double consumedCalories = 0;
        for (ConsumedFood cf : consumedFoods) {
            Optional<Food> foodOpt = foodRepository.findById(cf.getFoodId());
            if (foodOpt.isPresent()) {
                consumedCalories += foodOpt.get().getCalories();
            }
        }
        Map<String, Double> progress = new HashMap<>();
        progress.put("dailyNeeds", dailyNeeds);
        progress.put("consumedCalories", consumedCalories);
        progress.put("remainingCalories", dailyNeeds - consumedCalories);

        return progress;
    }
}
