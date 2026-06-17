package com.smartlogix.envios.strategy;

import org.springframework.stereotype.Component;


@Component
public class EnvioContext {

    private final TransportistaEconomicoStrategy economicoStrategy;
    private final TransportistaRapidoStrategy rapidoStrategy;
    private final TransportistaRegionalStrategy regionalStrategy;

    public EnvioContext(TransportistaEconomicoStrategy economicoStrategy,
                        TransportistaRapidoStrategy rapidoStrategy,
                        TransportistaRegionalStrategy regionalStrategy) {
        this.economicoStrategy = economicoStrategy;
        this.rapidoStrategy = rapidoStrategy;
        this.regionalStrategy = regionalStrategy;
    }

    public String asignarTransportista(String tipoEnvio, String region, double pesoKg) {
        TransportistaStrategy strategy = switch (tipoEnvio.toUpperCase()) {
            case "RAPIDO"    -> rapidoStrategy;
            case "REGIONAL"  -> regionalStrategy;
            default          -> economicoStrategy;
        };

        System.out.println("🎯 Seleccionando transportista: " + strategy.getNombre());
        return strategy.seleccionarTransportista(region, pesoKg);
    }
}