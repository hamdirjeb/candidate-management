package com.de.repository;

import com.de.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmailRepository extends JpaRepository<Email, Integer> {
    Optional<Email> findById(Integer id);
    Optional<Email> findTopByOrderByIdDesc();
    List<Email> findEmailsByCandidatesId(Integer candidateId);

}
