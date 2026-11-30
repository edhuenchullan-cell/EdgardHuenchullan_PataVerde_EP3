package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.model.Mascota;

import java.util.List;


public interface MascotaDAO {


    List<Mascota> obtenerTodos() throws PersistenciaException;


    void insertar(Mascota mascota) throws PersistenciaException;

    void actualizar(Mascota mascota) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
