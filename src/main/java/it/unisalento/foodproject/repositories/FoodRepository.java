package it.unisalento.foodproject.repositories;

import it.unisalento.foodproject.domain.Food;

import java.lang.StackWalker.Option;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface FoodRepository extends MongoRepository<Food, String> {

    List<Food> findByName(String name);
    Optional<Food> findByNameAndWeight(String name, String weight);

}
