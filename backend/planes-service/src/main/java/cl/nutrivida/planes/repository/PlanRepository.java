package cl.nutrivida.planes.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.nutrivida.planes.model.Plan;

public interface PlanRepository extends JpaRepository<Plan, Long> {
}