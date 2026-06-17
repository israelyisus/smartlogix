package com.smartlogix.envios.strategy;

import org.springframework.stereotype.Component;

@Component
public class TransportistaRapidoStrategy implements TransportistaStrategy {

    @Override
    public String seleccionarTransportista(String region, double pesoKg) {
        System.out.println("⚡ Buscando transportista express para región: " + region);
        if (pesoKg > 20) {
            return "DHL Express";
        }
        return switch (region.toLowerCase()) {
            case "metropolitana" -> "Uber";
            case "valparaíso"    -> "Yisus Express :3";
            default              -> "Chilexpress Express";
        };
    }

    @Override
    public String getNombre() {
        return "RAPIDO";
    }
}