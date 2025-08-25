package com.example.pedidos.domain.ports;

import java.util.Map;
import java.util.Set;

public interface ZonaCatalogPort {
  /** Devuelve mapa zonaId -> soporteRefrigeracion para zonas existentes entre las solicitadas */
  Map<String, Boolean> infoZonas(Set<String> ids);
}
