package com.smartlogix.envios.controller;

import com.smartlogix.envios.model.Envio;
import com.smartlogix.envios.service.EnvioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/envios")
public class EnvioController {

    private final EnvioService envioService;

    public EnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    @PostMapping("/asignar")
    public ResponseEntity<Envio> asignar(
            @RequestParam Long pedidoId,
            @RequestParam String direccion,
            @RequestParam(defaultValue = "ECONOMICO") String tipoEnvio,
            @RequestParam(defaultValue = "Metropolitana") String region,
            @RequestParam(defaultValue = "5.0") double pesoKg) {
        return ResponseEntity.ok(
            envioService.asignarTransportista(pedidoId, direccion, tipoEnvio, region, pesoKg)
        );
    }

    @GetMapping("/seguimiento/{pedidoId}")
    public ResponseEntity<?> seguimiento(@PathVariable Long pedidoId) {
        try {
            return ResponseEntity.ok(envioService.seguimiento(pedidoId));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Envio>> listar() {
        return ResponseEntity.ok(envioService.listarTodos());
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Envio> actualizarEstado(
            @PathVariable Long id,
            @RequestParam Envio.EstadoEnvio estado) {
        return ResponseEntity.ok(envioService.actualizarEstado(id, estado));
    }
}