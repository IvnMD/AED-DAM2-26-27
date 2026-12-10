package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntityOrm;
import ies.puesto.juegos.mapper.JuegoEntityOrmMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository("juegoJpaRepository")
@Transactional (readOnly=true)
public class JuegoJpaRepository implements IJuegoRepository {

    @Autowired
    private IJuegoJpaSpringRepository jpaSpring;

//    public JuegoJpaRepository(IJuegoJpaSpringRepository jpaSpring) {  //AL TENER @AUTOWIRED NO HACE FALTA INICIALIZARLO NI PONERLO FINAL
//        this.jpaSpring = jpaSpring;
//    }

    @Override
    public List<Juego> listar() {
        List<JuegoEntityOrm> listEntityOrm = jpaSpring.findAll();
        return listEntityOrm.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
//        return jpaSpring.findById(id).map(JuegoEntityOrmMapper::toDomain).stream().findFirst();
        Optional<JuegoEntityOrm> entity = jpaSpring.findById(id);
        if (entity.isEmpty()) {
            return Optional.empty();
        }
        JuegoEntityOrm juegoEntity = entity.get();
        Juego juego = JuegoEntityOrmMapper.toDomain(juegoEntity);
        return Optional.of(juego);
    }

    @Transactional (readOnly=false)
    @Override
    public long crear(DatosJuego datos) {
        JuegoEntityOrm entity = JuegoEntityOrmMapper.toEntity(datos);
        entity= jpaSpring.saveAndFlush(entity);
        return entity.getIdFila();

    }

    @Transactional (readOnly=false)
    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        if(buscarPorId(id).equals(Optional.empty())) {
            return Optional.empty();
        }
        JuegoEntityOrm entity = JuegoEntityOrmMapper.toEntity(datos);
        entity.setIdFila(id);
        jpaSpring.saveAndFlush(entity);
        Juego juego = JuegoEntityOrmMapper.toDomain(entity);
        return Optional.of(juego);
    }

    @Transactional (readOnly=false)
    @Override
    public boolean eliminar(long id) {
        jpaSpring.deleteById(id);
        return !jpaSpring.existsById(id);
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
//        List<JuegoEntityOrm> listEntityOrm = jpaSpring.findByNombreFila(texto);
        List<JuegoEntityOrm> listEntityOrm = jpaSpring.findByNombre(texto);
        return listEntityOrm.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
