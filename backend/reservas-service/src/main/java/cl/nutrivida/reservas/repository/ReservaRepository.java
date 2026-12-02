package cl.nutrivida.reservas.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.nutrivida.reservas.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByCorreoPacienteIgnoreCase(String correoPaciente);
}