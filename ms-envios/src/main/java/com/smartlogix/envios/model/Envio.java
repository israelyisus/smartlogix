package com.smartlogix.envios.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "envios")
@Data
@NoArgsConstructor
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long pedidoId;

    @Column(nullable = false)
    private String direccionEntrega;

    private String transportista;
    private String codigoSeguimiento;

    @Enumerated(EnumType.STRING)
    private EstadoEnvio estado = EstadoEnvio.PENDIENTE;

    @Column(updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public enum EstadoEnvio {
        PENDIENTE, EN_CAMINO, ENTREGADO, FALLIDO
    }
}
