package com.pradolabs.latencylab.repository;

import com.pradolabs.latencylab.model.entities.User;
import com.pradolabs.latencylab.model.projection.UserSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

    // Lento: carrega todos os campos da entidade User (findAll(Pageable) herdado de JpaRepository)
    // Rápido: busca apenas username e email mapeando para a projeção
    @Query("SELECT new com.pradolabs.latencylab.model.projection.UserSummaryProjection(u.username, u.email) FROM User u")
    Page<UserSummaryProjection> findAllSummaries(Pageable pageable);
}
