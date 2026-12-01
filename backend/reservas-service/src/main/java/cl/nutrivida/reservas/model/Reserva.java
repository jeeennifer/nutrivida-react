package cl.nutrivida.reservas.model;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reservas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String correoPaciente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 20)
    private String hora;

    @Column(nullable = false)
    private Integer total;

    // Planes reservados: se guardan en la tabla reserva_detalle
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reserva_detalle", joinColumns = @JoinColumn(name = "reserva_id"))
    @OrderColumn(name = "posicion")
    private List<DetalleReserva> detalle;
}