package com.example.pedidos.domain.ports;

import com.example.pedidos.domain.model.Pedido;

import java.util.List;

public interface PedidoRepositoryPort {
  void guardarBatch(List<Pedido> pedidos);
  boolean existeNumeroPedido(String numeroPedido);
}
