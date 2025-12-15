package dao;

import modelos.Inmueble;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de Acceso a Datos (DAO) para los Inmuebles
 * Esta clase se encarga de gestionar todas las consultas relacionadas con las casas o pisos
 * Permite obtener el catálogo completo o buscar una casa concreta por su ID
 *
 * @author Bego
 */
public class InmuebleDao {

    /**
     * Declaración de constantes
     * Consultas
     */

    private final String SQL_SELECT_ALL = "SELECT * FROM inmuebles";
    private final String SQL_SELECT_BY_ID = "SELECT * FROM inmuebles WHERE id_inmueble = ?";


    /**
     * Método que obtiene una lista con todas las casas disponibles en la base de datos
     * Útil para mostrar el catálogo completo en la tabla de inmuebles
     *
     * @return Lista de objetos Inmueble
     */
    public List<Inmueble> obtenerTodos() {
        List<Inmueble> lista = new ArrayList<>();

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            // Recorremos fila a fila todos los resultados
            while (rs.next()) {
                lista.add(mapearInmueble(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Método que convierte una fila de la base de datos en un objeto Inmueble de Java
     * Rellena todos los datos
     *
     * @param resultado El resultado de la consulta posicionado en la fila actual
     * @return Objeto Inmueble relleno
     * @throws SQLException Si falla la lectura de alguna columna
     */
    private Inmueble mapearInmueble(ResultSet resultado) throws SQLException {
        Inmueble i = new Inmueble();

        // Leemos cada columna por su nombre en la base de datos
        i.setIdInmueble(resultado.getInt("id_inmueble"));
        i.setCodigoReferencia(resultado.getString("codigo_referencia"));
        i.setUbicacion(resultado.getString("ubicacion"));
        i.setMetrosCuadrados(resultado.getInt("metros_cuadrados"));
        i.setNumHabitaciones(resultado.getInt("num_habitaciones"));
        i.setNumBanos(resultado.getInt("num_banos"));
        i.setPrecioMensual(resultado.getDouble("precio_mensual"));

        return i;
    }
}