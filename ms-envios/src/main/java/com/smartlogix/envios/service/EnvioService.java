package com.smartlogix.envios.service;

import com.smartlogix.envios.model.Envio;
import com.smartlogix.envios.repository.EnvioRepository;
import com.smartlogix.envios.strategy.EnvioContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class EnvioService {

    private final EnvioRepository envioRepository;
    private final EnvioContext envioContext;

    public EnvioService(EnvioRepository envioRepository, EnvioContext envioContext) {
        this.envioRepository = envioRepository;
        this.envioContext = envioContext;
    }

    @Transactional
    public Envio asignarTransportista(Long pedidoId, String direccion,
                                       String tipoEnvio, String region, double pesoKg) {
        // selecciona el transportista según la estrategia
        String transportista = envioContext.asignarTransportista(tipoEnvio, region, pesoKg);

        Envio envio = new Envio();
        envio.setPedidoId(pedidoId);
        envio.setDireccionEntrega(direccion);
        envio.setTransportista(transportista);
        envio.setCodigoSeguimiento("SL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        envio.setEstado(Envio.EstadoEnvio.EN_CAMINO);

        System.out.println("🚚 Transportista asignado: " + transportista + " para pedido #" + pedidoId);
        return envioRepository.save(envio);
    }

    public Envio seguimiento(Long pedidoId) {
        return envioRepository.findByPedidoId(pedidoId)
            .orElseThrow(() -> new RuntimeException("Envío no encontrado para pedido: " + pedidoId));
    }

    public List<Envio> listarTodos() {
        return envioRepository.findAll();
    }

    @Transactional
    public Envio actualizarEstado(Long id, Envio.EstadoEnvio estado) {
        Envio envio = envioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Envío no encontrado: " + id));
        envio.setEstado(estado);
        return envioRepository.save(envio);
    }
}