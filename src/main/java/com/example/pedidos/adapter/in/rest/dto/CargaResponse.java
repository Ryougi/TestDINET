package com.example.pedidos.adapter.in.rest.dto;

import java.util.List;
import java.util.Map;

public record CargaResponse(
    int totalProcesados,
    int guardados,
    int conError,
    List<ErrorDetalle> errores,
    Map<String, Long> erroresAgrupados
) {}
