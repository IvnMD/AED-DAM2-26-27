package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("SELECT t FROM TallerEntity t WHERE LOCATE(:texto, t.nombre) > 0 ORDER BY t.id ASC")
    List<TallerEntity> buscarPorNombreLiteral(@Param("texto") String texto);

    @Query("SELECT t FROM TallerEntity t WHERE t.categoria = :categoria AND t.duracionMinutos <= :maxMinutos ORDER BY t.duracionMinutos ASC, t.id ASC")
    List<TallerEntity> buscarPorCategoriaYDuracion(@Param("categoria") String categoria, @Param("maxMinutos") int maxMinutos);

    @Query("SELECT t FROM TallerEntity t WHERE :participantes BETWEEN t.minParticipantes AND t.maxParticipantes AND t.duracionMinutos <= :maxMinutos ORDER BY t.precioCentimos ASC, t.id ASC")
    List<TallerEntity> buscarCandidatosParaGrupo(@Param("participantes") int participantes, @Param("maxMinutos") int maxMinutos, PageRequest pagina);

    @Modifying
    @Transactional
    @Query("DELETE FROM TallerEntity t WHERE t.id = :id")
    int eliminarPorId(@Param("id") long id);
}
