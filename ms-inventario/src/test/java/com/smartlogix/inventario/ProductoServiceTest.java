package com.smartlogix.inventario;

import com.smartlogix.inventario.dto.ProductoDTO;
import com.smartlogix.inventario.model.Producto;
import com.smartlogix.inventario.repository.ProductoRepository;
import com.smartlogix.inventario.service.ProductoService;
import com.smartlogix.inventario.singleton.AlertaStockManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para ProductoService
 * Patrón AAA: Arrange - Act - Assert
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - ProductoService")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto productoBase;

    @BeforeEach
    void setUp() {
        // Resetear Singleton entre pruebas
        productoBase = new Producto();
        productoBase.setId(1L);
        productoBase.setNombre("Notebook HP");
        productoBase.setSku("NB-HP-001");
        productoBase.setPrecio(new BigDecimal("499990"));
        productoBase.setStockActual(50);
        productoBase.setStockMinimo(5);
        productoBase.setCategoria("Tecnología");
    }

    // ─── PRUEBA 1: Crear producto exitosamente ────────────────────────────────

    @Test
    @DisplayName("Crear producto con SKU único retorna producto guardado")
    void testCrearProductoExitoso() {
        // ARRANGE
        ProductoDTO dto = new ProductoDTO();
        dto.setNombre("Notebook HP");
        dto.setSku("NB-HP-001");
        dto.setPrecio(new BigDecimal("499990"));
        dto.setStockActual(50);
        dto.setStockMinimo(5);
        dto.setCategoria("Tecnología");

        when(productoRepository.existsBySku("NB-HP-001")).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenReturn(productoBase);

        // ACT
        Producto resultado = productoService.crear(dto);

        // ASSERT
        assertNotNull(resultado);
        assertEquals("NB-HP-001", resultado.getSku());
        assertEquals("Notebook HP", resultado.getNombre());
        assertEquals(50, resultado.getStockActual());
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    // ─── PRUEBA 2: Crear producto con SKU duplicado ───────────────────────────

    @Test
    @DisplayName("Crear producto con SKU duplicado lanza IllegalArgumentException")
    void testCrearProductoSkuDuplicadoLanzaExcepcion() {
        // ARRANGE
        ProductoDTO dto = new ProductoDTO();
        dto.setSku("NB-HP-001");
        dto.setNombre("Otro Notebook");
        dto.setPrecio(new BigDecimal("299990"));
        dto.setStockActual(10);
        dto.setStockMinimo(2);

        when(productoRepository.existsBySku("NB-HP-001")).thenReturn(true);

        // ACT + ASSERT
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> productoService.crear(dto)
        );

        assertTrue(ex.getMessage().contains("NB-HP-001"));
        verify(productoRepository, never()).save(any());
    }

    // ─── PRUEBA 3: Reservar stock correctamente ───────────────────────────────

    @Test
    @DisplayName("Reservar stock descuenta correctamente las unidades")
    void testReservarStockExitoso() {
        // ARRANGE: producto con 50 unidades, se reservan 10
        productoBase.setStockActual(50);
        productoBase.setStockMinimo(5);

        Producto productoActualizado = new Producto();
        productoActualizado.setSku("NB-HP-001");
        productoActualizado.setNombre("Notebook HP");
        productoActualizado.setStockActual(40); // 50 - 10
        productoActualizado.setStockMinimo(5);

        when(productoRepository.findBySku("NB-HP-001")).thenReturn(Optional.of(productoBase));
        when(productoRepository.save(any(Producto.class))).thenReturn(productoActualizado);

        // ACT
        Producto resultado = productoService.reservarStock("NB-HP-001", 10);

        // ASSERT
        assertNotNull(resultado);
        assertEquals(40, resultado.getStockActual());
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    // ─── PRUEBA 4: Reservar más stock del disponible ──────────────────────────

    @Test
    @DisplayName("Reservar más unidades de las disponibles lanza IllegalStateException")
    void testReservarStockInsuficienteLanzaExcepcion() {
        // ARRANGE: producto con 5 unidades, se intenta reservar 100
        productoBase.setStockActual(5);

        when(productoRepository.findBySku("NB-HP-001")).thenReturn(Optional.of(productoBase));

        // ACT + ASSERT
        IllegalStateException ex = assertThrows(
            IllegalStateException.class,
            () -> productoService.reservarStock("NB-HP-001", 100)
        );

        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        verify(productoRepository, never()).save(any());
    }

    // ─── PRUEBA 5: Reservar stock activa alerta Singleton ────────────────────

    @Test
    @DisplayName("Reservar stock que cae bajo mínimo activa alerta Singleton")
    void testReservarStockActivaAlertaSingleton() {
        // ARRANGE: stock actual 8, mínimo 5, se reservan 5 → queda 3 (bajo mínimo)
        productoBase.setStockActual(8);
        productoBase.setStockMinimo(5);

        Producto productoActualizado = new Producto();
        productoActualizado.setSku("NB-HP-001");
        productoActualizado.setNombre("Notebook HP");
        productoActualizado.setStockActual(3); // bajo el mínimo de 5
        productoActualizado.setStockMinimo(5);

        when(productoRepository.findBySku("NB-HP-001")).thenReturn(Optional.of(productoBase));
        when(productoRepository.save(any(Producto.class))).thenReturn(productoActualizado);

        int alertasAntes = AlertaStockManager.getInstance().getTotalAlertasGeneradas();

        // ACT
        productoService.reservarStock("NB-HP-001", 5);

        // ASSERT: el Singleton registró una alerta nueva
        int alertasDespues = AlertaStockManager.getInstance().getTotalAlertasGeneradas();
        assertTrue(alertasDespues > alertasAntes,
            "El Singleton debería haber registrado una nueva alerta de stock bajo");
    }

    // ─── PRUEBA 6: Buscar producto por SKU existente ──────────────────────────

    @Test
    @DisplayName("Buscar producto por SKU existente retorna el producto")
    void testBuscarPorSkuExistente() {
        // ARRANGE
        when(productoRepository.findBySku("NB-HP-001")).thenReturn(Optional.of(productoBase));

        // ACT
        Optional<Producto> resultado = productoService.buscarPorSku("NB-HP-001");

        // ASSERT
        assertTrue(resultado.isPresent());
        assertEquals("NB-HP-001", resultado.get().getSku());
    }

    // ─── PRUEBA 7: Alertas de stock bajo ─────────────────────────────────────

    @Test
    @DisplayName("Listar alertas de stock bajo retorna productos con stock insuficiente")
    void testListarAlertasStockBajo() {
        // ARRANGE: producto con stock bajo el mínimo
        Producto productoBajoStock = new Producto();
        productoBajoStock.setSku("MS-LG-002");
        productoBajoStock.setNombre("Mouse Logitech");
        productoBajoStock.setStockActual(3);
        productoBajoStock.setStockMinimo(10);

        when(productoRepository.findProductosConStockBajo())
            .thenReturn(List.of(productoBajoStock));

        // ACT
        List<Producto> alertas = productoService.alertasStockBajo();

        // ASSERT
        assertFalse(alertas.isEmpty());
        assertEquals(1, alertas.size());
        assertEquals("MS-LG-002", alertas.get(0).getSku());
    }
}