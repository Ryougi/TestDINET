package com.example.pedidos.adapter.out.persistence.repo;

import com.example.pedidos.adapter.out.persistence.entity.CargaIdempotenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CargaIdempotenciaRepository extends JpaRepository<CargaIdempotenciaEntity, UUID> {
  boolean existsByIdempotencyKeyAndArchivoHash(String key, String hash);
}
