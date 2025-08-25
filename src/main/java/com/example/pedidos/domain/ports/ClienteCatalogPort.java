package com.example.pedidos.domain.ports;

import java.util.Set;

public interface ClienteCatalogPort {
  /** Devuelve IDs de clientes existentes de entre los solicitados */
  Set<String> existentes(Set<String> ids);
}
