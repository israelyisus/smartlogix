package com.smartlogix.envios.strategy;

import org.springframework.stereotype.Component;

@Component
public class TransportistaEconomicoStrategy implements TransportistaStrategy {

    @Override
    public String seleccionarTransportista(String region, double pesoKg) {
        System.out.println("💰 Buscando transportista económico para región: " + region);
        return switch (region.toLowerCase()) {
            case "metropolitana" -> "Starken";
            case "valparaíso"    -> "Chilexpress";
            case "biobío"        -> "Blue Express";
            default              -> "Correos de Chile";
        };
    }

    @Override
    public String getNombre() {
        return "ECONOMICO";
    }
}