package it.unisalento.foodproject.repositories;

import it.unisalento.foodproject.domain.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {



}
