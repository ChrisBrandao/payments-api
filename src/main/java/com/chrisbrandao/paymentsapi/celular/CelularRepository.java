package com.chrisbrandao.paymentsapi.celular;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CelularRepository extends JpaRepository<Celular, UUID> {
}