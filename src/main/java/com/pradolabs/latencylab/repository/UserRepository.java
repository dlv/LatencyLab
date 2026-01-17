package com.pradolabs.latencylab.repository;

import com.pradolabs.latencylab.model.dto.responses.UserResponse;
import com.pradolabs.latencylab.model.dto.UserSummary;
import com.pradolabs.latencylab.model.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    // Lento: Busca todos os campos
    List<User> findAll();

    // Rápido: Busca apenas username e email mapeando para o Record
    @Query("SELECT new com.pradolabs.latencylab.model.dto.UserSummary(u.username, u.email) FROM User u")
    List<UserSummary> findAllSummaries();
}
