package cl.duoc.gameverso.model;

/**
 * Contrato común para todos los videojuegos: cada tipo calcula su precio final
 * con su propia regla.
 */
public interface Calculable {

    int calcularPrecioFinal();
}
