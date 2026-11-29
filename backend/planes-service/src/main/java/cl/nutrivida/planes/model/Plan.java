package cl.nutrivida.planes.model;

import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "planes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String etiqueta;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(length = 500)
    private String descripcionLarga;

    // Lista de textos: se guarda en la tabla plan_incluye
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "plan_incluye", joinColumns = @JoinColumn(name = "plan_id"))
    @OrderColumn(name = "posicion")
    @Column(name = "detalle", nullable = false, length = 150)
    private List<String> incluye;

    @Column(nullable = false)
    private Integer precio;

    @Column(nullable = false)
    private Integer stock;

    private String imagen;
}