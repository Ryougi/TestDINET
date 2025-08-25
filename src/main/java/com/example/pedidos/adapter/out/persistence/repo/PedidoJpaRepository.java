package com.example.pedidos.adapter.out.persistence.repo;

import com.example.pedidos.adapter.out.persistence.entity.PedidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PedidoJpaRepository extends JpaRepository<PedidoEntity, UUID> {
  boolean existsByNumeroPedido(String numeroPedido);
}
