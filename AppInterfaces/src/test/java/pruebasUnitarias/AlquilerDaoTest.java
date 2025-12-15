package pruebasUnitarias; // O el paquete donde lo pongas

import dao.AlquilerDao;
import modelos.Alquiler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class AlquilerDaoTest {

    /**
     * PRUEBA 1: Verificar que la búsqueda devuelve resultados
     * cuando hay datos en ese rango de fechas
     */
    @Test
    @DisplayName("Búsqueda por Fechas con Éxito")
    public void testBuscarAlquileresConResultados() {
        // Preparación
        AlquilerDao dao = new AlquilerDao();

        // Definimos un rango de fechas donde sabemos que hay datos
        Calendar cal = Calendar.getInstance();

        cal.set(2000, Calendar.JANUARY, 1);
        Date fechaInicio = cal.getTime();

        cal.set(2100, Calendar.DECEMBER, 31);
        Date fechaFin = cal.getTime();

        // Ejecución
        // Llamamos al método que queremos probar
        List<Alquiler> resultados = dao.buscarAlquileresPorFecha(fechaInicio, fechaFin);

        // Verificación
        Assertions.assertNotNull(resultados, "La lista no debería ser nula");

        // La lista debe tener elementos porque pusimos un rango muy amplio
        Assertions.assertTrue(resultados.size() > 0, "Debería haber encontrado al menos 1 alquiler");

        // Imprimimos para ver por consola que funciona
        System.out.println(" Prueba 1 Éxitosa: Se encontraron " + resultados.size() + " alquileres.");
    }

    /**
     * PRUEBA 2: Verificar que devuelve una lista vacía
     * cuando buscamos en una fecha imposible
     */
    @Test
    @DisplayName("Búsqueda sin Resultados")
    public void testBuscarAlquileresVacios() {
        // Preparación
        AlquilerDao dao = new AlquilerDao();

        // Rango de fechas antiguo donde no hay datos
        Calendar cal = Calendar.getInstance();
        cal.set(1800, Calendar.JANUARY, 1);
        Date fechaInicio = cal.getTime();
        cal.set(1800, Calendar.DECEMBER, 31);
        Date fechaFin = cal.getTime();

        // Ejecución
        List<Alquiler> resultados = dao.buscarAlquileresPorFecha(fechaInicio, fechaFin);

        // Verificación
        Assertions.assertNotNull(resultados, "La lista nunca debe ser null, sino estar vacía");
        Assertions.assertEquals(0, resultados.size(), "La lista debería estar vacía para fechas antiguas");

        System.out.println("Prueba 2 Éxitosa: El sistema manejó bien la búsqueda sin resultados.");
    }
}