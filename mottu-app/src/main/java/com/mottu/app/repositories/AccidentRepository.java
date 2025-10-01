package com.mottu.app.repositories;

import com.mottu.app.entities.Accident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccidentRepository extends JpaRepository<Accident, Long> {
    Optional<Accident> findByDescription(String description);

}