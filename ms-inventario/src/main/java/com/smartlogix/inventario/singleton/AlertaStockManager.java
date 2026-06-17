package com.smartlogix.inventario.singleton;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AlertaStockManager {


    private static volatile AlertaStockManager instance = null;
    private final List<String> alertas = new ArrayList<>();
    private int totalAlertasGeneradas = 0;
    private AlertaStockManager() {
        System.out.println("🔔 AlertaStockManager (Singleton) inicializado");
    }

    public static AlertaStockManager getInstance() {
        if (instance == null) {
            synchronized (AlertaStockManager.class) {
                if (instance == null) {
                    instance = new AlertaStockManager();
                }
            }
        }
        return instance;
    }

    public void registrarAlerta(String sku, String nombre, int stockActual, int stockMinimo) {
        String alerta = "[" + LocalDateTime.now() + "] ⚠️ STOCK BAJO - "
            + nombre + " (SKU: " + sku + ") "
            + "Stock actual: " + stockActual + " | Mínimo: " + stockMinimo;

        alertas.add(alerta);
        totalAlertasGeneradas++;

        System.out.println("🔔 Alerta registrada #" + totalAlertasGeneradas + ": " + alerta);
    }

    public List<String> getAlertas() {
        return new ArrayList<>(alertas);
    }

    public int getTotalAlertasGeneradas() {
        return totalAlertasGeneradas;
    }

    public void limpiarAlertas() {
        alertas.clear();
        System.out.println("🧹 [SINGLETON] Alertas limpiadas");
    }
}