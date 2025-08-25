package com.example.pedidos.application;

import com.example.pedidos.adapter.in.rest.dto.CargaResponse;
import com.example.pedidos.adapter.in.rest.dto.ErrorDetalle;
import com.example.pedidos.common.Errores;
import com.example.pedidos.domain.model.Estado;
import com.example.pedidos.domain.model.Pedido;
import com.example.pedidos.domain.ports.PedidoRepositoryPort;
import com.example.pedidos.domain.service.ValidacionPedidosService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CargarPedidosUseCase {

  private final ValidacionPedidosService validacion;
  private final PedidoRepositoryPort pedidoRepo;
  private final int batchSize;

  public CargarPedidosUseCase(ValidacionPedidosService validacion,
                              PedidoRepositoryPort pedidoRepo,
                              @Value("${app.carga-pedidos.batch-size:500}") int batchSize) {
    this.validacion = validacion;
    this.pedidoRepo = pedidoRepo;
    this.batchSize = Math.max(1, Math.min(batchSize, 1000));
  }

  public CargaResponse ejecutar(MultipartFile file) throws IOException {
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
      CSVParser parser = CSVFormat.DEFAULT
          .builder()
          .setHeader()
          .setSkipHeaderRecord(true)
          .setIgnoreEmptyLines(true)
          .setTrim(true)
          .build()
          .parse(reader);

      List<CSVRecord> records = parser.getRecords();

      int totalProcesados = 0;
      int guardados = 0;
      Map<Integer, List<Errores>> erroresAcumulados = new LinkedHashMap<>();

      for (int i = 0; i < records.size(); i += batchSize) {
        int toIndex = Math.min(i + batchSize, records.size());
        List<CSVRecord> batch = records.subList(i, toIndex);

        Map<Integer, Pedido> pedidosPorLinea = new LinkedHashMap<>();
        for (CSVRecord rec : batch) {
          int linea = (int) rec.getRecordNumber(); // número real de línea en el archivo
          Pedido p = mapear(rec);
          pedidosPorLinea.put(linea, p);
        }

        var resultado = validacion.validarLote(pedidosPorLinea);
        // persistir
        if (!resultado.validos().isEmpty()) {
          pedidoRepo.guardarBatch(resultado.validos());
          guardados += resultado.validos().size();
        }

        erroresAcumulados.putAll(resultado.erroresPorLinea());
        totalProcesados += batch.size();
      }

      List<ErrorDetalle> detalles = erroresAcumulados.entrySet().stream()
          .flatMap(e -> e.getValue().stream().map(err -> new ErrorDetalle(e.getKey(), err.name())))
          .collect(Collectors.toList());

      return new CargaResponse(totalProcesados, guardados, detalles.size(), detalles, agrupar(detalles));
    }
  }

  private Pedido mapear(CSVRecord rec) {
    String numeroPedido = rec.get("numeroPedido");
    String clienteId = rec.get("clienteId");
    String zonaId = rec.get("zonaEntrega");
    String estadoStr = rec.get("estado");
    String fechaStr = rec.get("fechaEntrega");
    String requiere = rec.get("requiereRefrigeracion");

    Estado estado = null;
    try {
      estado = Estado.valueOf(estadoStr);
    } catch (Exception ignored) {}

    LocalDate fecha = LocalDate.parse(fechaStr);
    boolean req = Boolean.parseBoolean(requiere);

    return new Pedido(numeroPedido, clienteId, zonaId, fecha, estado, req);
  }

  private Map<String, Long> agrupar(List<ErrorDetalle> detalles) {
    return detalles.stream().collect(Collectors.groupingBy(ErrorDetalle::motivo, LinkedHashMap::new, Collectors.counting()));
  }
}
