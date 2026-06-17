package com.smartlogix.envios.strategy;

public interface TransportistaStrategy {
    String seleccionarTransportista(String region, double pesoKg);
    String getNombre();
}