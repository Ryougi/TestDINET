package com.example.pedidos.adapter.in.rest;

import com.example.pedidos.adapter.in.rest.dto.CargaResponse;
import com.example.pedidos.application.CargarPedidosUseCase;
import com.example.pedidos.common.Errores;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/pedidos")
public class PedidosController {

  private static final Logger log = LoggerFactory.getLogger(PedidosController.class);

  private final CargarPedidosUseCase useCase;
  private final IdempotencyService idempotencyService;

  public PedidosController(CargarPedidosUseCase useCase, IdempotencyService idempotencyService) {
    this.useCase = useCase;
    this.idempotencyService = idempotencyService;
  }

  @PostMapping(value = "/cargar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<?> cargar(@RequestPart("file") MultipartFile file, HttpServletRequest request) throws IOException {
    String idemKey = request.getHeader("Idempotency-Key");
    if (!StringUtils.hasText(idemKey)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
          "code", "HEADER_REQUERIDO",
          "message", "Header Idempotency-Key es obligatorio",
          "details", new String[]{}));
    }

    String hash = calcularSha256(file.getBytes());
    if (idempotencyService.existe(idemKey, hash)) {
      log.info("Reintento idempotente detectado");
      return ResponseEntity.ok(Map.of(
          "code", "IDEMPOTENT_REPLAY",
          "message", "La carga ya fue registrada con esta Idempotency-Key y archivo",
          "details", new String[]{}));
    }

    CargaResponse resp = useCase.ejecutar(file);
    idempotencyService.registrar(idemKey, hash);
    return ResponseEntity.ok(resp);
  }

  private String calcularSha256(byte[] bytes) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(md.digest(bytes));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
