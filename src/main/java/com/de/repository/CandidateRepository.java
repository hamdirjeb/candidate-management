package com.de.repository;

import com.de.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidateRepository extends JpaRepository<Candidate, Integer> {

    Optional<Candidate> findByEmail(String email);
    Optional<Candidate> findByCin(String cin);
    Optional<Candidate> findByPassport(String passport);
    List<Candidate> findByMatchingSessionId(Integer matchingId);
}
