package pro.elevateme.springdockerdemo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pro.elevateme.springdockerdemo.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
