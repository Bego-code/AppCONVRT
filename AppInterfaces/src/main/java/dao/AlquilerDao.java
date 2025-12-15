package dao;

import modelos.Alquiler;
import modelos.Inmueble;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Clase de Acceso a Datos (DAO) para los Alquileres
 * Esta clase es la encargada de hablar con la base de datos
 * Contiene todas las consultas SQL necesarias para buscar contratos,
 * filtrar por clientes o fechas, y reconstruir los objetos completos
 *
 * @author Bego
 */
public class AlquilerDao {

    /**
     * Declaración de constante
     * Consulta SQL base para obtener el desglose completo.
     * Hacemos un JOIN (unión) entre tres tablas:
     * 'historial_mensual' (Pagos y estado)
     * 'alquileres' (Datos del contrato y cliente)
     * 'inmuebles' (Datos de la casa)
     * </p>
     */
    private final String SQL_DESGLOSE =
            "SELECT h.fecha_mes, h.precio_pagado, h.estado, " +
                    "       a.num_expediente, a.fecha_entrada, a.tiempo_estimado_meses, " +
                    "       a.nombre_cliente, a.dni_cliente, a.telefono_cliente, a.email_cliente, a.direccion_facturacion, " +
                    "       a.id_inmueble, " +
                    "       i.codigo_referencia, i.ubicacion, i.metros_cuadrados, i.num_habitaciones, i.num_banos, i.precio_mensual " +
                    "FROM historial_mensual h " +
                    "INNER JOIN alquileres a ON h.num_expediente = a.num_expediente " +
                    "INNER JOIN inmuebles i ON a.id_inmueble = i.id_inmueble ";


    /**
     * Métodos de búsquedas
     *
     * Busca los alquileres asociados a un cliente específico por su nombre
     * Se utiliza principalmente desde la pantalla de Login
     *
     * @param nombre El nombre (o parte del nombre) del cliente a buscar
     * @return Lista de alquileres encontrados
     */
    public List<Alquiler> buscarAlquileresPorNombreCliente(String nombre) {
        List<Alquiler> lista = new ArrayList<>();
        // Añadimos el filtro WHERE y ordenamos por fecha
        String sql = SQL_DESGLOSE + "WHERE a.nombre_cliente LIKE ? ORDER BY h.fecha_mes ASC";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Buscamos coincidencias parciales
            ps.setString(1, "%" + nombre + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Convertimos cada fila de la base de datos en un objeto Java
                    lista.add(mapearDesglose(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar por nombre: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Busca alquileres dentro de un rango de fechas concreto
     * Se utiliza desde el botón "Buscar" del panel de filtros
     *
     * @param fechaInicio Fecha desde la que empezar a buscar
     * @param fechaFin Fecha hasta la que buscar
     * @return Lista de alquileres en ese periodo
     */
    public List<Alquiler> buscarAlquileresPorFecha(Date fechaInicio, Date fechaFin) {
        List<Alquiler> lista = new ArrayList<>();
        String sql = SQL_DESGLOSE + "WHERE h.fecha_mes BETWEEN ? AND ? ORDER BY h.fecha_mes ASC";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Convertimos las fechas de Java a fechas de SQL
            ps.setDate(1, new java.sql.Date(fechaInicio.getTime()));
            ps.setDate(2, new java.sql.Date(fechaFin.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDesglose(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar por fechas: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Realizamos una búsqueda combinada por nombre de cliente y por rango de fechas
     *
     * @param nombre Nombre del cliente
     * @param fechaInicio Fecha inicio
     * @param fechaFin Fecha fin
     * @return Lista de alquileres filtrados
     */
    public List<Alquiler> buscarAlquileresPorNombreYFecha(String nombre, Date fechaInicio, Date fechaFin) {
        List<Alquiler> lista = new ArrayList<>();

        String sql = SQL_DESGLOSE +
                "WHERE a.nombre_cliente LIKE ? " +
                "AND h.fecha_mes BETWEEN ? AND ? " +
                "ORDER BY h.fecha_mes ASC";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");
            ps.setDate(2, new java.sql.Date(fechaInicio.getTime()));
            ps.setDate(3, new java.sql.Date(fechaFin.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDesglose(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda combinada: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Convierte una fila de resultados de la base de datos (ResultSet)
     * en un objeto 'Alquiler' completo
     * Método para no repetir el código de lectura en cada consulta
     * Rellena los datos del contrato, los del cliente, los del inmueble y los del pago mensual
     *
     * @param resultados El cursor de resultados de la base de datos.
     * @return Un objeto Alquiler con todos los datos rellenos.
     * @throws SQLException Si ocurre algún error al leer las columnas.
     */
    private Alquiler mapearDesglose(ResultSet resultados) throws SQLException {
        Alquiler a = new Alquiler();

        // Datos básicos del Contrato y Cliente
        a.setNumeroExpediente(resultados.getString("num_expediente"));
        a.setNombreCliente(resultados.getString("nombre_cliente"));
        a.setDniCliente(resultados.getString("dni_cliente"));


        // Datos del Inmueble
        // Creamos un objeto Inmueble aparte y lo rellenamos
        Inmueble i = new Inmueble();
        i.setIdInmueble(resultados.getInt("id_inmueble"));
        i.setCodigoReferencia(resultados.getString("codigo_referencia"));
        i.setUbicacion(resultados.getString("ubicacion"));
        i.setMetrosCuadrados(resultados.getInt("metros_cuadrados"));
        i.setNumHabitaciones(resultados.getInt("num_habitaciones"));
        i.setNumBanos(resultados.getInt("num_banos"));
        i.setPrecioMensual(resultados.getDouble("precio_mensual"));

        // Guardamos el inmueble dentro del alquiler
        a.setInmuebleObj(i);


        // Datos del Historial de Pagos
        a.setFechaMes(resultados.getDate("fecha_mes"));
        a.setPrecioMes(resultados.getDouble("precio_pagado"));
        a.setEstadoMes(resultados.getString("estado"));

        return a;
    }
}