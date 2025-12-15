package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Configuración de la conexión
    // Asegúrate de que el nombre de la base de datos es  'smartocupation'
    // '?serverTimezone=UTC' ayuda a evitar errores de zona horaria en versiones nuevas de MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/smartocupation?serverTimezone=UTC";

    // Usuario y Contraseña
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Método para obtener la conexión
    public static Connection conectar() {
        Connection conexion = null;
        try {
            // Cargar el driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Intentar conectar
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);

            //Error si no consigue conectar
        } catch (ClassNotFoundException e) {
            System.out.println("Error: No se encontró el Driver de MySQL. Revisa el pom.xml");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Error: Fallo al conectar con la Base de Datos.");
            System.out.println("Verifica que XAMPP/MySQL esté encendido y el usuario/contraseña sean correctos.");
            e.printStackTrace();
        }
        return conexion;
    }
}