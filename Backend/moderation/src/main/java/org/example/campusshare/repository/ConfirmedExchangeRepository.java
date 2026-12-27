package org.example.campusshare.repository;

import org.example.campusshare.entity.ConfirmedExchange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfirmedExchangeRepository extends JpaRepository<ConfirmedExchange, Long> {
}
