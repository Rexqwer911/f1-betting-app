package com.f1betting.adapters.persistence;

import com.f1betting.modules.outcome.domain.Outcome;
import org.springframework.data.jpa.repository.JpaRepository;

interface JpaOutcomeRepository extends JpaRepository<Outcome, String> {
}

