package com.example.pedidos.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "pedidos", indexes = {@Index(name="idx_pedidos_estado_fecha", columnList="estado, fecha_entrega")})
@Getter @Setter
public class PedidoEntity {
  @Id
  @UuidGenerator
  private UUID id;

  @Column(name="numero_pedido", unique = true, nullable = false, length = 64)
  private String numeroPedido;

  @Column(name="cliente_id", nullable = false, length = 64)
  private String clienteId;

  @Column(name="zona_id", nullable = false, length = 64)
  private String zonaId;

  @Column(name="fecha_entrega", nullable = false)
  private LocalDate fechaEntrega;

  @Column(name="estado", nullable = false, length = 16)
  private String estado;

  @Column(name="requiere_refrigeracion", nullable = false)
  private boolean requiereRefrigeracion;
}
