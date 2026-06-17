package com.smartlogix.inventario.controller;

import com.smartlogix.inventario.dto.ProductoDTO;
import com.smartlogix.inventario.model.Producto;
import com.smartlogix.inventario.service.ProductoService;
import com.smartlogix.inventario.singleton.AlertaStockManager;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventario")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping("/productos")
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(productoService.listarTodos());
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<Producto> buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/productos")
    public ResponseEntity<?> crear(@Valid @RequestBody ProductoDTO dto) {
        try {
            Producto creado = productoService.crear(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/productos/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @Valid @RequestBody ProductoDTO dto) {
        try {
            return ResponseEntity.ok(productoService.actualizar(id, dto));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/productos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoint interno: llamado por ms-pedidos para reservar stock
    @PostMapping("/productos/{sku}/reservar")
    public ResponseEntity<?> reservar(@PathVariable String sku,
                                      @RequestParam int cantidad) {
        try {
            return ResponseEntity.ok(productoService.reservarStock(sku, cantidad));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", e.getMessage()));
        }
    }

    // Endpoint compensatorio: libera stock si el pedido falla
    @PostMapping("/productos/{sku}/liberar")
    public ResponseEntity<Void> liberar(@PathVariable String sku,
                                        @RequestParam int cantidad) {
        productoService.liberarStock(sku, cantidad);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/alertas/stock-bajo")
    public ResponseEntity<List<Producto>> alertasStockBajo() {
        return ResponseEntity.ok(productoService.alertasStockBajo());
    }

    @GetMapping("/alertas/historial")
    public ResponseEntity<?> historialAlertas() {
        AlertaStockManager manager = AlertaStockManager.getInstance();
        return ResponseEntity.ok(Map.of(
            "totalAlertas", manager.getTotalAlertasGeneradas(),
            "alertas", manager.getAlertas()
        ));
    }
}