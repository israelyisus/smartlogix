package com.smartlogix.inventario.service;

import com.smartlogix.inventario.dto.ProductoDTO;
import com.smartlogix.inventario.model.Producto;
import com.smartlogix.inventario.repository.ProductoRepository;
import com.smartlogix.inventario.singleton.AlertaStockManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Optional<Producto> buscarPorSku(String sku) {
        return productoRepository.findBySku(sku);
    }

    @Transactional
    public Producto crear(ProductoDTO dto) {
        if (productoRepository.existsBySku(dto.getSku())) {
            throw new IllegalArgumentException("Ya existe un producto con SKU: " + dto.getSku());
        }

        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setSku(dto.getSku());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStockActual(dto.getStockActual());
        producto.setStockMinimo(dto.getStockMinimo());
        producto.setCategoria(dto.getCategoria());

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, ProductoDTO dto) {
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStockActual(dto.getStockActual());
        producto.setStockMinimo(dto.getStockMinimo());
        producto.setCategoria(dto.getCategoria());

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto reservarStock(String sku, int cantidad) {
        Producto producto = productoRepository.findBySku(sku)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado con SKU: " + sku));

        if (producto.getStockActual() < cantidad) {
            throw new IllegalStateException("Stock insuficiente para SKU: " + sku
                + " (disponible: " + producto.getStockActual()
                + ", solicitado: " + cantidad + ")");
        }

        producto.setStockActual(producto.getStockActual() - cantidad);
        Producto guardado = productoRepository.save(producto);

        // Singleton Pattern: una sola instancia gestiona todas las alertas
        if (guardado.tieneStockBajo()) {
            AlertaStockManager.getInstance().registrarAlerta(
                guardado.getSku(),
                guardado.getNombre(),
                guardado.getStockActual(),
                guardado.getStockMinimo()
            );
        }

        return guardado;
    }

    @Transactional
    public void liberarStock(String sku, int cantidad) {
        Producto producto = productoRepository.findBySku(sku)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado con SKU: " + sku));

        producto.setStockActual(producto.getStockActual() + cantidad);
        productoRepository.save(producto);
        System.out.println("↩️ Stock liberado para SKU: " + sku + " (cantidad: " + cantidad + ")");
    }

    public List<Producto> alertasStockBajo() {
        return productoRepository.findProductosConStockBajo();
    }

    @Transactional
    public void eliminar(Long id) {
        productoRepository.deleteById(id);
    }
}