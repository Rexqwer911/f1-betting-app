package com.f1betting.adapters.persistence;

import com.f1betting.modules.user.domain.UserTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

interface JpaUserTransactionRepository extends JpaRepository<UserTransaction, Long> {
}

