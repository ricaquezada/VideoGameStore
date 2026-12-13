package cl.duoc.gameverso.dao;

public class PersitenciaException extends Exception {

    public PersitenciaException(String mensage){
        super(mensage);
    }

    public PersitenciaException(String mensage, Throwable causa){
        super(mensage,causa);
    }
}
