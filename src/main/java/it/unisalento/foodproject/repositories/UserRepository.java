package it.unisalento.foodproject.repositories;

import it.unisalento.foodproject.domain.User;

import java.lang.StackWalker.Option;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {

    User findByEmail(String email);

}
