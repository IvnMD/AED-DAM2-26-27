package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.entity.TallerEntityOrm;
import ies.puesto.talleres.mapper.TallerEntityOrmMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * Nota: Construye las query para cada una de las operaciones de busqueda especificas
 * TallerSpringDataRepository
 */
@Repository("talerJpaDataRepository")
@Transactional(readOnly = true)
public interface TallerSpringDataRepository extends JpaRepository<TallerEntity, Long> {




    default List<TallerEntity> buscarPorNombreLiteral(String texto) {

    }

    default List<TallerEntity> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    default List<TallerEntity> buscarCandidatosParaGrupo(int participantes, int maxMinutos, Pageable pagina) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    default int eliminarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
