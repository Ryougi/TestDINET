package com.example.pedidos.adapter.in.rest;

import com.example.pedidos.adapter.out.persistence.entity.CargaIdempotenciaEntity;
import com.example.pedidos.adapter.out.persistence.repo.CargaIdempotenciaRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class IdempotencyService {

  private final CargaIdempotenciaRepository repo;

  public IdempotencyService(CargaIdempotenciaRepository repo) {
    this.repo = repo;
  }

  public boolean existe(String key, String hash) {
    return repo.existsByIdempotencyKeyAndArchivoHash(key, hash);
  }

  public void registrar(String key, String hash) {
    CargaIdempotenciaEntity e = new CargaIdempotenciaEntity();
    e.setId(UUID.randomUUID());
    e.setIdempotencyKey(key);
    e.setArchivoHash(hash);
    repo.save(e);
  }
}
