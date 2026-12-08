package ies.puesto.juegos.model;

public record DatosJuego(
        String nombreSolicitado,
        String categoriaSolicitada,
        int precioSolicitado,
        int minJugadoresSolicitado,
        int maxJugadoresSolicitado,
        int duracionSolicitada) {

    @Override
    public String categoriaSolicitada() {
        return categoriaSolicitada;
    }

    @Override
    public String nombreSolicitado() {
        return nombreSolicitado;
    }

    @Override
    public int precioSolicitado() {
        return precioSolicitado;
    }

    @Override
    public int minJugadoresSolicitado() {
        return minJugadoresSolicitado;
    }

    @Override
    public int maxJugadoresSolicitado() {
        return maxJugadoresSolicitado;
    }

    @Override
    public int duracionSolicitada() {
        return duracionSolicitada;
    }
}
