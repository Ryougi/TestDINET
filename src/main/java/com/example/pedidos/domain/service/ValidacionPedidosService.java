package com.example.pedidos.domain.service;

import com.example.pedidos.common.Errores;
import com.example.pedidos.domain.model.Estado;
import com.example.pedidos.domain.model.Pedido;
import com.example.pedidos.domain.ports.ClienteCatalogPort;
import com.example.pedidos.domain.ports.PedidoRepositoryPort;
import com.example.pedidos.domain.ports.ZonaCatalogPort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

public class ValidacionPedidosService {

  private final ClienteCatalogPort clienteCatalog;
  private final ZonaCatalogPort zonaCatalog;
  private final PedidoRepositoryPort pedidoRepo;
  private final ZoneId zonaHorariaValidacion;
  private final Clock clock;

  public record ResultadoValidacion(List<Pedido> validos, Map<Integer, List<Errores>> erroresPorLinea) {}

  public ValidacionPedidosService(ClienteCatalogPort clienteCatalog,
                                  ZonaCatalogPort zonaCatalog,
                                  PedidoRepositoryPort pedidoRepo,
                                  ZoneId zonaHorariaValidacion,
                                  Clock clock) {
    this.clienteCatalog = clienteCatalog;
    this.zonaCatalog = zonaCatalog;
    this.pedidoRepo = pedidoRepo;
    this.zonaHorariaValidacion = zonaHorariaValidacion;
    this.clock = clock;
  }

  public ResultadoValidacion validarLote(Map<Integer, Pedido> pedidosPorLinea) {
    // Precargar catálogos
    Set<String> clientes = pedidosPorLinea.values().stream().map(Pedido::clienteId).collect(Collectors.toSet());
    Set<String> zonas = pedidosPorLinea.values().stream().map(Pedido::zonaId).collect(Collectors.toSet());

    Set<String> clientesExistentes = clienteCatalog.existentes(clientes);
    Map<String, Boolean> zonaInfo = zonaCatalog.infoZonas(zonas);

    Map<Integer, List<Errores>> errores = new LinkedHashMap<>();
    List<Pedido> validos = new ArrayList<>();

    LocalDate hoy = LocalDate.now(clock.withZone(zonaHorariaValidacion));

    pedidosPorLinea.forEach((linea, p) -> {
      List<Errores> errs = new ArrayList<>();

      if (!clientesExistentes.contains(p.clienteId())) {
        errs.add(Errores.CLIENTE_NO_ENCONTRADO);
      }

      if (!zonaInfo.containsKey(p.zonaId())) {
        errs.add(Errores.ZONA_INVALIDA);
      }

      if (p.fechaEntrega().isBefore(hoy)) {
        errs.add(Errores.FECHA_INVALIDA);
      }

      if (p.estado() == null || !EnumSet.allOf(Estado.class).contains(p.estado())) {
        errs.add(Errores.ESTADO_INVALIDO);
      }

      if (pedidoRepo.existeNumeroPedido(p.numeroPedido())) {
        errs.add(Errores.DUPLICADO);
      }

      if (Boolean.TRUE.equals(p.requiereRefrigeracion())) {
        Boolean zonaSoporta = zonaInfo.get(p.zonaId());
        if (zonaSoporta != null && !zonaSoporta) {
          errs.add(Errores.CADENA_FRIO_NO_SOPORTADA);
        }
      }

      if (errs.isEmpty()) {
        validos.add(p);
      } else {
        errores.put(linea, errs);
      }
    });

    return new ResultadoValidacion(validos, errores);
  }
}
