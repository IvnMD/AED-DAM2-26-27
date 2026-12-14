package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.entity.TallerEntityOrm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ITallerJpaSpringRepository extends JpaRepository<TallerEntity, Long> {
    List<TallerEntityOrm> findByNombre(String texto);
}
