package ies.puesto.talleres.mapper;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.entity.TallerEntityOrm;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

public class TallerEntityOrmMapper
{

    private TallerEntityOrmMapper(){

    }
    public static Taller toDomain(TallerEntityOrm entity) {
        return new Taller(entity.getId(), entity.getNombre(),
                entity.getCategoria(), entity.getPrecioCentimos(),
                entity.getMinParticipantes(), entity.getMaxParticipantes(),
                entity.getDuracionMinutos());
    }

    public static TallerEntity toEntity(DatosTaller datos) {
        return new TallerEntity(datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(),
                datos.minParticipantesSolicitado(), datos.maxParticipantesSolicitado(), datos.duracionSolicitada());
    }
}
