package cl.nutrivida.planes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.nutrivida.planes.model.Plan;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    // Devuelve 1 si descontó, o 0 si el plan no existe o no tiene cupos suficientes
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Plan p SET p.stock = p.stock - :cantidad "
            + "WHERE p.id = :id AND p.stock >= :cantidad")
    int descontarStock(@Param("id") Long id, @Param("cantidad") int cantidad);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Plan p SET p.stock = p.stock + :cantidad WHERE p.id = :id")
    int devolverStock(@Param("id") Long id, @Param("cantidad") int cantidad);
}