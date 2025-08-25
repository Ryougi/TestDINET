package com.example.pedidos.adapter.out.catalogos;

import com.example.pedidos.adapter.out.persistence.entity.ZonaEntity;
import com.example.pedidos.adapter.out.persistence.repo.ZonaJpaRepository;
import com.example.pedidos.domain.ports.ZonaCatalogPort;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ZonaCatalogAdapter implements ZonaCatalogPort {

  private final ZonaJpaRepository repo;

  public ZonaCatalogAdapter(ZonaJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public Map<String, Boolean> infoZonas(Set<String> ids) {
    return repo.findAllById(ids).stream().collect(Collectors.toMap(ZonaEntity::getId, ZonaEntity::isSoporteRefrigeracion));
  }
}
