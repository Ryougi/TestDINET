package com.example.pedidos.adapter.out.persistence;

import com.example.pedidos.adapter.out.persistence.entity.PedidoEntity;
import com.example.pedidos.adapter.out.persistence.repo.PedidoJpaRepository;
import com.example.pedidos.domain.model.Pedido;
import com.example.pedidos.domain.ports.PedidoRepositoryPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class PedidoRepositoryAdapter implements PedidoRepositoryPort {

  private final PedidoJpaRepository repo;

  public PedidoRepositoryAdapter(PedidoJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  @Transactional
  public void guardarBatch(List<Pedido> pedidos) {
    List<PedidoEntity> entities = pedidos.stream().map(p -> {
      PedidoEntity e = new PedidoEntity();
      e.setNumeroPedido(p.numeroPedido());
      e.setClienteId(p.clienteId());
      e.setZonaId(p.zonaId());
      e.setFechaEntrega(p.fechaEntrega());
      e.setEstado(p.estado().name());
      e.setRequiereRefrigeracion(p.requiereRefrigeracion());
      return e;
    }).toList();
    repo.saveAll(entities);
  }

  @Override
  public boolean existeNumeroPedido(String numeroPedido) {
    return repo.existsByNumeroPedido(numeroPedido);
  }
}
