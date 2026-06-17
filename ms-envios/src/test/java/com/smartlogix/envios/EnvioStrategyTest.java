package com.smartlogix.envios;

import com.smartlogix.envios.strategy.EnvioContext;
import com.smartlogix.envios.strategy.TransportistaEconomicoStrategy;
import com.smartlogix.envios.strategy.TransportistaRapidoStrategy;
import com.smartlogix.envios.strategy.TransportistaRegionalStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para Strategy Pattern
 * Patrón AAA: Arrange - Act - Assert
 */
@DisplayName("Pruebas unitarias - Strategy Pattern (ms-envios)")
class EnvioStrategyTest {

    private EnvioContext envioContext;
    private TransportistaEconomicoStrategy economicoStrategy;
    private TransportistaRapidoStrategy rapidoStrategy;
    private TransportistaRegionalStrategy regionalStrategy;

    @BeforeEach
    void setUp() {
        economicoStrategy = new TransportistaEconomicoStrategy();
        rapidoStrategy    = new TransportistaRapidoStrategy();
        regionalStrategy  = new TransportistaRegionalStrategy();
        envioContext      = new EnvioContext(economicoStrategy, rapidoStrategy, regionalStrategy);
    }

    // ─── PRUEBA 1: Strategy Rápido en Metropolitana ───────────────────────────

    @Test
    @DisplayName("Strategy RAPIDO en región Metropolitana asigna Uber Flash")
    void testStrategyRapidoMetropolitana() {
        // ARRANGE
        String tipoEnvio = "RAPIDO";
        String region    = "Metropolitana";
        double pesoKg    = 5.0;

        // ACT
        String transportista = envioContext.asignarTransportista(tipoEnvio, region, pesoKg);

        // ASSERT
        assertEquals("Uber", transportista);
    }

    // ─── PRUEBA 2: Strategy Regional en zona extrema ──────────────────────────

    @Test
    @DisplayName("Strategy REGIONAL en Magallanes asigna Aerocargo Sur")
    void testStrategyRegionalMagallanes() {
        // ARRANGE
        String tipoEnvio = "REGIONAL";
        String region    = "Magallanes";
        double pesoKg    = 10.0;

        // ACT
        String transportista = envioContext.asignarTransportista(tipoEnvio, region, pesoKg);

        // ASSERT
        assertEquals("Aerocargo Sur", transportista);
    }

    // ─── PRUEBA 3: Strategy Económico por defecto ─────────────────────────────

    @Test
    @DisplayName("Strategy ECONOMICO en Metropolitana asigna Starken")
    void testStrategyEconomicoMetropolitana() {
        // ARRANGE
        String tipoEnvio = "ECONOMICO";
        String region    = "Metropolitana";
        double pesoKg    = 3.0;

        // ACT
        String transportista = envioContext.asignarTransportista(tipoEnvio, region, pesoKg);

        // ASSERT
        assertEquals("Starken", transportista);
    }

    // ─── PRUEBA 4: Strategy desconocido usa Económico por defecto ────────────

    @Test
    @DisplayName("Tipo de envío desconocido usa estrategia Económica por defecto")
    void testStrategyDesconocidoUsaEconomico() {
        // ARRANGE
        String tipoEnvio = "DESCONOCIDO";
        String region    = "Valparaíso";
        double pesoKg    = 2.0;

        // ACT
        String transportista = envioContext.asignarTransportista(tipoEnvio, region, pesoKg);

        // ASSERT
        assertNotNull(transportista);
        assertFalse(transportista.isEmpty());
        assertEquals("Chilexpress", transportista);
    }

    // ─── PRUEBA 5: Strategy Rápido con peso mayor a 20kg ─────────────────────

    @Test
    @DisplayName("Strategy RAPIDO con peso mayor a 20kg asigna DHL Express")
    void testStrategyRapidoPesoMayorVeinteKg() {
        // ARRANGE
        String tipoEnvio = "RAPIDO";
        String region    = "Metropolitana";
        double pesoKg    = 25.0;

        // ACT
        String transportista = envioContext.asignarTransportista(tipoEnvio, region, pesoKg);

        // ASSERT
        assertEquals("DHL Express", transportista);
    }

    // ─── PRUEBA 6: Strategy Regional en Araucanía ────────────────────────────

    @Test
    @DisplayName("Strategy REGIONAL en Araucanía asigna Turbus Cargo")
    void testStrategyRegionalAraucania() {
        // ARRANGE
        String tipoEnvio = "REGIONAL";
        String region    = "Araucanía";
        double pesoKg    = 8.0;

        // ACT
        String transportista = envioContext.asignarTransportista(tipoEnvio, region, pesoKg);

        // ASSERT
        assertEquals("Turbus Cargo", transportista);
    }

    // ─── PRUEBA 7: Verificar nombre de cada estrategia ───────────────────────

    @Test
    @DisplayName("Cada estrategia retorna su nombre correcto")
    void testNombreEstrategias() {
        // ARRANGE + ACT + ASSERT
        assertEquals("ECONOMICO", economicoStrategy.getNombre());
        assertEquals("RAPIDO",    rapidoStrategy.getNombre());
        assertEquals("REGIONAL",  regionalStrategy.getNombre());
    }
}