package com.smartlogix.envios.strategy;

import org.springframework.stereotype.Component;

@Component
public class TransportistaRegionalStrategy implements TransportistaStrategy {

    @Override
    public String seleccionarTransportista(String region, double pesoKg) {
        System.out.println("🗺️ Buscando transportista regional para: " + region);
        return switch (region.toLowerCase()) {
            case "arica", "tarapacá"          -> "Pullman Cargo Norte";
            case "magallanes", "aysén"         -> "Aerocargo Sur";
            case "araucanía", "los ríos"       -> "Turbus Cargo";
            default                            -> "Starken Regional";
        };
    }

    @Override
    public String getNombre() {
        return "REGIONAL";
    }
}