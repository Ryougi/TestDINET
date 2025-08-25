package com.example.pedidos.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="cargas_idempotencia", uniqueConstraints = @UniqueConstraint(name="uk_idem_key_hash", columnNames = {"idempotency_key","archivo_hash"}))
@Getter @Setter
public class CargaIdempotenciaEntity {
  @Id
  @UuidGenerator
  private UUID id;

  @Column(name="idempotency_key", nullable=false, length=128)
  private String idempotencyKey;

  @Column(name="archivo_hash", nullable=false, length=128)
  private String archivoHash;
}
