package it.unisalento.foodproject.repositories;

import it.unisalento.foodproject.domain.ConsumedFood;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface ConsumedFoodRepository extends MongoRepository<ConsumedFood, String> {
    
    List<ConsumedFood> findByUserIdAndConsumptionDate(String userId, LocalDate consumptionDate);
    
}
