package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Gato;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import java.sql.Types;

public class MascotaDAOImpl implements MascotaDAO {

    private static final int TIPO_PERRO = 1;
    private static final int TIPO_GATO = 2;

    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {
        List<Mascota> mascotas = new ArrayList<>();
        String sql = "SELECT * FROM mascota ORDER BY id";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String nombre = rs.getString("nombre");
                int edad = rs.getInt("edad");
                double peso = rs.getDouble("peso");

                Mascota mascota;
                if (idTipo == TIPO_PERRO) {
                    String raza = rs.getString("raza");
                    boolean vacunado = rs.getInt("vacunado") == 1;
                    boolean adopcion = rs.getInt("disponible_adopcion") == 1;
                    mascota = new Perro(nombre, edad, peso, raza, vacunado, adopcion);
                } else {
                    boolean exterior = rs.getInt("vive_exterior") == 1;
                    mascota = new Gato(nombre, edad, peso, exterior);
                }

                mascota.setId(id);
                mascotas.add(mascota);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de mascotas.", e);
        }

        return mascotas;
    }

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        String sql = "INSERT INTO mascota (id_tipo, nombre, edad, peso, raza, vacunado, "
                + "disponible_adopcion, vive_exterior) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(2, mascota.getNombre());
            ps.setInt(3, mascota.getEdad());
            ps.setDouble(4, mascota.getPeso());

            if (mascota instanceof Perro) {
                Perro perro = (Perro) mascota;
                ps.setInt(1, TIPO_PERRO);
                ps.setString(5, perro.getRaza());
                ps.setInt(6, aNumero(perro.isVacunado()));
                ps.setInt(7, aNumero(perro.isDisponibleAdopcion()));
                ps.setNull(8, Types.NUMERIC);
            } else {
                Gato gato = (Gato) mascota;
                ps.setInt(1, TIPO_GATO);
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.NUMERIC);
                ps.setNull(7, Types.NUMERIC);
                ps.setInt(8, aNumero(gato.isViveExterior()));
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la mascota.", e);
        }
    }

    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        String sql = "UPDATE mascota SET nombre = ?, edad = ?, peso = ?, raza = ?, vacunado = ?, "
                + "disponible_adopcion = ?, vive_exterior = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mascota.getNombre());
            ps.setInt(2, mascota.getEdad());
            ps.setDouble(3, mascota.getPeso());

            if (mascota instanceof Perro) {
                Perro perro = (Perro) mascota;
                ps.setString(4, perro.getRaza());
                ps.setInt(5, aNumero(perro.isVacunado()));
                ps.setInt(6, aNumero(perro.isDisponibleAdopcion()));
                ps.setNull(7, Types.NUMERIC);
            } else {
                Gato gato = (Gato) mascota;
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.NUMERIC);
                ps.setNull(6, Types.NUMERIC);
                ps.setInt(7, aNumero(gato.isViveExterior()));
            }

            ps.setInt(8, mascota.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la mascota.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM mascota WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la mascota.", e);
        }
    }

    private int aNumero(boolean valor) {
        if (valor) {
            return 1;
        }
        return 0;
    }
}