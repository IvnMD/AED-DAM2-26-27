package ies.puesto.juegos.repository.entity;

public class JuegoEntity {
    private  long idFila;
    private  String nombreFila;
    private String categoriaFila;
    private int precioFila;
    private int minJugadoresFila;
    private int maxJugadoresFila;
    private int duracionFila;

    public JuegoEntity(long idFila, String nombreFila, String categoriaFila, int precioFila, int minJugadoresFila, int maxJugadoresFila, int duracionFila) {
        this.idFila = idFila;
        this.nombreFila = nombreFila;
        this.categoriaFila = categoriaFila;
        this.precioFila = precioFila;
        this.minJugadoresFila = minJugadoresFila;
        this.maxJugadoresFila = maxJugadoresFila;
        this.duracionFila = duracionFila;
    }

    public JuegoEntity(long idFila) {
        this.idFila = idFila;
    }

    public JuegoEntity() {
    }


}
