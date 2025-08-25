package com.example.pedidos.domain.model;

import java.time.LocalDate;

public record Pedido(
    String numeroPedido,
    String clienteId,
    String zonaId,
    LocalDate fechaEntrega,
    Estado estado,
    boolean requiereRefrigeracion
) {}
