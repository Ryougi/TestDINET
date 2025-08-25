package com.example.pedidos.adapter.out.catalogos;

import com.example.pedidos.adapter.out.persistence.repo.ClienteJpaRepository;
import com.example.pedidos.domain.ports.ClienteCatalogPort;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ClienteCatalogAdapter implements ClienteCatalogPort {

  private final ClienteJpaRepository repo;

  public ClienteCatalogAdapter(ClienteJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public Set<String> existentes(Set<String> ids) {
    return repo.findAllById(ids).stream().map(c -> c.getId()).collect(Collectors.toSet());
  }
}
