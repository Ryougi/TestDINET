package com.example.pedidos.domain.service;

import com.example.pedidos.common.Errores;
import com.example.pedidos.domain.model.Estado;
import com.example.pedidos.domain.model.Pedido;
import com.example.pedidos.domain.ports.ClienteCatalogPort;
import com.example.pedidos.domain.ports.PedidoRepositoryPort;
import com.example.pedidos.domain.ports.ZonaCatalogPort;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ValidacionPedidosServiceTest {

  @Test
  void validaPedidoCorrecto() {
    ClienteCatalogPort clientePort = ids -> ids; // todos existen
    ZonaCatalogPort zonaPort = ids -> ids.stream().collect(java.util.stream.Collectors.toMap(id -> id, id -> true));
    PedidoRepositoryPort pedidoRepo = mock(PedidoRepositoryPort.class);
    when(pedidoRepo.existeNumeroPedido("P001")).thenReturn(false);

    ZoneId lima = ZoneId.of("America/Lima");
    Clock fixed = Clock.fixed(Instant.parse("2025-08-01T00:00:00Z"), lima);

    ValidacionPedidosService svc = new ValidacionPedidosService(clientePort, zonaPort, pedidoRepo, lima, fixed);

    Pedido p = new Pedido("P001", "CLI-1", "Z1", LocalDate.of(2025,8,10), Estado.PENDIENTE, true);
    Map<Integer, Pedido> mapa = new LinkedHashMap<>();
    mapa.put(2, p);

    var res = svc.validarLote(mapa);
    assertEquals(1, res.validos().size());
    assertTrue(res.erroresPorLinea().isEmpty());
  }

  @Test
  void detectaErrores() {
    ClienteCatalogPort clientePort = ids -> Set.of(); // ninguno existe
    ZonaCatalogPort zonaPort = ids -> Map.of(); // ninguna zona
    PedidoRepositoryPort pedidoRepo = mock(PedidoRepositoryPort.class);
    when(pedidoRepo.existeNumeroPedido("P001")).thenReturn(true);

    ZoneId lima = ZoneId.of("America/Lima");
    Clock fixed = Clock.fixed(Instant.parse("2025-08-20T00:00:00Z"), lima);

    ValidacionPedidosService svc = new ValidacionPedidosService(clientePort, zonaPort, pedidoRepo, lima, fixed);

    Pedido p = new Pedido("P001", "CLI-1", "Z1", LocalDate.of(2025,8,10), Estado.PENDIENTE, true);
    Map<Integer, Pedido> mapa = new LinkedHashMap<>();
    mapa.put(2, p);

    var res = svc.validarLote(mapa);
    assertEquals(0, res.validos().size());
    assertTrue(res.erroresPorLinea().containsKey(2));
    var errs = res.erroresPorLinea().get(2);
    assertTrue(errs.contains(Errores.CLIENTE_NO_ENCONTRADO));
    assertTrue(errs.contains(Errores.ZONA_INVALIDA));
    assertTrue(errs.contains(Errores.FECHA_INVALIDA));
    assertTrue(errs.contains(Errores.DUPLICADO));
  }
}
