package com.ibms.backend.repository;

import com.ibms.backend.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByIsActiveTrueOrderByFullNameAsc();
}
