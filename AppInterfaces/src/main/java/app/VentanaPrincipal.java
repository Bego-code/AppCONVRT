package app;

// --- IMPORTS ---
// Interfaz gráfica y eventos

import com.formdev.flatlaf.ui.FlatLineBorder;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

// Capa de Datos y Modelos
import dao.AlquilerDao;
import dao.InmuebleDao;
import modelos.Alquiler;
import modelos.Inmueble;

/**
 * Ventana Principal de la aplicación SmartOcupation.
 * Es el núcleo del sistema. Aquí el usuario puede navegar entre alquileres e inmuebles,
 * consultar tablas de datos con filtros por fecha o cliente y Generar informes de estado
 * Se utiliza un diseño de tarjetas (CardLayout) para cambiar de pantalla sin cerrar la ventana
 *
 * @author Bego
 */
public class VentanaPrincipal extends JFrame {

    /**
     * Declaración de variables
     */
    private JPanel pantallaPrincipal; // Panel
    private JPanel panelMenu;         // Barra lateral izquierda
    private JPanel panelContenido;    // Centro cambiante (donde van las tablas)

    // Botones del Menú Lateral creados en una clase a parte
    // Variables que se crearan en el constructor para personalizarlas
    private JButton buttonAlquileres;
    private JButton buttonInmuebles;

    // Botones de acción
    private JButton buttonAtras;   // Volver al Login
    private JButton buttonBuscar;  // Filtrar por fechas
    private JButton buttonInforme; // Generar el informe

    // Vista de los CardLayout
    private JPanel visionAlquileres;
    private JPanel visionInmuebles;

    // Tablas
    private JTable tablaAlquileres;
    private DefaultTableModel modeloTablaAlquileres;

    private JTable tablaInmuebles;
    private DefaultTableModel modeloTablaInmuebles;

    // Filtros y fechas
    private JPanel panelFiltros;
    private JPanel contenedorInicio;
    private JPanel contenedorFin;
    private JDateChooser dateChooserInicio;
    private JDateChooser dateChooserFin;

    //Variable que guarda el nombre del cliente si hemos entrado desde el Login
    //Si es null, significa que estamos viendo todos los datos sin filtro de nombre
    private String clienteLogueado = null;


    /**
     * Constructor de la ventana
     */
    public VentanaPrincipal() {
        // Configuración básica de la ventana
        super(""); //Sin nombre para que se mimetice con la pantalla
        setContentPane(pantallaPrincipal);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null); // Centrar en el monitor

        // Aplicamos estilos visuales
        configurarEstilos();

        // Preparamos los calendarios de fecha
        inicializarCalendarios();

        // Configuramos el sistema de navegación (CardLayout)
        // Le decimos al panel central que funcione como una baraja de cartas
        panelContenido.setLayout(new CardLayout());

        // Añadimos las dos pantallas disponibles a la "baraja"
        panelContenido.add(visionAlquileres, "VISTA_ALQUILERES");
        panelContenido.add(visionInmuebles, "VISTA_INMUEBLES");

        // Montamos el menú lateral
        configurarMenuLateral();

        // Configuramos el resto de botones (Atrás, Informe, Buscar)
        configurarBotonesAccion();

        // Configuramos las tablas
        configurarTablaDesglose(); // Tabla de arriba (Alquileres)
        configurarTablaInmuebles(); // Tabla de abajo (Inmuebles)

        // Mostramos todas las casas disponibles
        cargarTodosLosInmuebles();

        // Personalizacion de la cabecera de la tabla
        personalizarTabla(tablaAlquileres);
        personalizarTabla(tablaInmuebles);
    }


    /**
     * Inicializa los selectores de fecha (JDateChooser) y los coloca en sus paneles
     */
    private void inicializarCalendarios() {
        dateChooserInicio = new JDateChooser();
        dateChooserFin = new JDateChooser();
        dateChooserInicio.setDateFormatString("dd/MM/yyyy");
        dateChooserFin.setDateFormatString("dd/MM/yyyy");

        // Usamos BorderLayout para que el calendario llene todo el hueco del panel contenedor
        contenedorInicio.setLayout(new BorderLayout());
        contenedorFin.setLayout(new BorderLayout());
        contenedorInicio.add(dateChooserInicio, BorderLayout.CENTER);
        contenedorFin.add(dateChooserFin, BorderLayout.CENTER);
    }

    /**
     * Configuramos el diseño y comportamiento del menú lateral izquierdo
     * Usamos un GridLayout con huecos vacíos para centrar los botones verticalmente
     */
    private void configurarMenuLateral() {
        // Configuramos las acciones de los botones (Listeners)
        buttonAlquileres.addActionListener(e -> {
            cambiarVista("VISTA_ALQUILERES");
            actualizarEstiloPestanas((BotonMenu) buttonAlquileres);
        });
        buttonInmuebles.addActionListener(e -> {
            cambiarVista("VISTA_INMUEBLES");
            actualizarEstiloPestanas((BotonMenu) buttonInmuebles);
        });

        // Usamos una rejilla de 4 filas x 1 columna con 15px de separación
        panelMenu.setLayout(new GridLayout(4, 1, 0, 15));

        // Primera de arriba vacía (transparente)
        JPanel espacioArriba = new JPanel();
        espacioArriba.setOpaque(false);
        panelMenu.add(espacioArriba);

        // Segunda fila Botón Alquileres
        panelMenu.add(buttonAlquileres);

        // Tercera fina Botón Inmuebles
        panelMenu.add(buttonInmuebles);

        // Cuarta fila vacia (transparente)
        JPanel espacioAbajo = new JPanel();
        espacioAbajo.setOpaque(false);
        panelMenu.add(espacioAbajo);

        // Refrescamos para que se apliquen los cambios
        panelMenu.revalidate();
        panelMenu.repaint();
    }

    /**
     * Configura el estilo y comportamiento de los botones 'Atrás', 'Informe' y 'Buscar'.
     */
    private void configurarBotonesAccion() {
        // Botón Atras para volver al Login
        buttonAtras.setCursor(new Cursor(Cursor.HAND_CURSOR));
        //Usamos FlatLaf.style para poder curvar las esquinas
        buttonAtras.putClientProperty("FlatLaf.style",
                "arc: 30; margin: 8,20,8,20; font: bold 14 'Century Gothic'; " +
                        "background: #272727; foreground: #FFFFFF; " +
                        "hoverBackground: #272727; hoverForeground: #56C8C0FF");

        buttonAtras.addActionListener(e -> {
            new VentanaLogin().setVisible(true);
            this.dispose(); // Cerramos esta ventana
        });

        // Botón Crear informe
        if (buttonInforme != null) {
            buttonInforme.setCursor(new Cursor(Cursor.HAND_CURSOR));
            buttonInforme.putClientProperty("FlatLaf.style", "arc: 30; margin: 8,20,8,20; font: bold 14 'Century Gothic'; background: #FFFFFF; foreground: #272727; hoverBackground: #56C8C0FF; hoverForeground: #FFFFFF");

            // AQUÍ LLAMAMOS AL MÉTODO QUE TE DABA ERROR
            buttonInforme.addActionListener(e -> generarInforme());
        } else {
            System.err.println("¡ERROR! buttonInforme es NULL. Revisa el archivo .form");
        }

        // Botón Buscar
        if (buttonBuscar != null) {
            buttonBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
            buttonBuscar.putClientProperty("FlatLaf.style",
                    "arc: 30; margin: 8,20,8,20; font: bold 14 'Century Gothic'; " +
                            "background: #FFFFFF; foreground: #272727; " +
                            "hoverBackground: #56C8C0FF; hoverForeground: #FFFFFF");

            buttonBuscar.addActionListener(e -> buscarPorFechas());
        }
    }

    /**
     * Aplicamos estilos FlatLaf a los paneles contenedores
     */
    private void configurarEstilos() {
        if (visionAlquileres != null)
            visionAlquileres.putClientProperty("FlatLaf.style", "arc: 20; background: #ffffff");
        if (visionInmuebles != null)
            visionInmuebles.putClientProperty("FlatLaf.style", "arc: 20; background: #ffffff");

        if (panelMenu != null) {
            panelMenu.putClientProperty("FlatLaf.style", "arc: 50;");
            panelMenu.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 0));
        }
        if (panelFiltros != null) {
            panelFiltros.putClientProperty("FlatLaf.style", "arc: 50;");
            panelFiltros.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        }
    }

    /**
     * Método que inicia la ventana filtrando por un cliente específico
     * Es llamado desde Login
     *
     * @param nombreBusqueda Nombre del cliente a buscar
     * @return true si se encontraron datos, false si no
     */
    public boolean iniciarFiltroCliente(String nombreBusqueda) {
        // 1. Mostramos la vista principal
        cambiarVista("VISTA_ALQUILERES");
        actualizarEstiloPestanas((BotonMenu) buttonAlquileres);

        // Guardamos el nombre
        this.clienteLogueado = nombreBusqueda;

        //Consultamos a la base de datos
        AlquilerDao dao = new AlquilerDao();
        List<Alquiler> resultados = dao.buscarAlquileresPorNombreCliente(nombreBusqueda);

        // Si no hay nada, avisamos
        if (resultados.isEmpty()) return false;

        // Rellenamos ambas tablas con los datos encontrados
        rellenarTablaDesglose(resultados);
        rellenarTablaInmuebles(resultados);

        return true;
    }

    /**
     * Realiza la búsqueda de alquileres filtrando por el rango de fechas
     *
     */
    private void buscarPorFechas() {
        if (dateChooserInicio.getDate() == null || dateChooserFin.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Por favor, selecciona fecha de Inicio y Fin.");
            return;
        }

        AlquilerDao dao = new AlquilerDao();
        List<Alquiler> resultados;

        // Decidimos qué búsqueda hacer en función de si hay cliente o no
        if (clienteLogueado != null && !clienteLogueado.isEmpty()) {
            resultados = dao.buscarAlquileresPorNombreYFecha(clienteLogueado, dateChooserInicio.getDate(), dateChooserFin.getDate());
        } else {
            resultados = dao.buscarAlquileresPorFecha(dateChooserInicio.getDate(), dateChooserFin.getDate());
        }

        // Actualizamos las tablas
        rellenarTablaDesglose(resultados);
        rellenarTablaInmuebles(resultados);

        if (resultados.isEmpty()) {
            String msg = "No se encontraron alquileres en ese rango de fechas";
            if (clienteLogueado != null) msg += " para el cliente: " + clienteLogueado;
            JOptionPane.showMessageDialog(this, msg, "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Genera un informe de texto
     * Incluye cálculos de totales y contadores
     */

    private void generarInforme() {
        // Verificamos si hay datos
        if (modeloTablaAlquileres.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para generar el informe.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Elegimos ruta de guardado
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Informe - SmartOcupation");
        fileChooser.setSelectedFile(new File("Informe_Ventas_2025.txt"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();

            try (FileWriter fw = new FileWriter(archivo)) {

                // Variables Calculadas para el resumen final
                double totalImporte = 0;
                double totalDeuda = 0;
                int totalRegistros = modeloTablaAlquileres.getRowCount();
                int contPagados = 0;
                int contNoPagados = 0;

                // Bloque TITLE
                fw.write("____________________________________________________________________________________\n");
                fw.write(String.format("%-20s %50s\n", "SMARTOCUPATION", "INFORME DE ALQUILERES"));
                fw.write("____________________________________________________________________________________\n\n");

                // Bloque PAGE HEADER
                // Usamos java.util.Date para evitar conflictos
                fw.write(" Fecha de Emisión: " + new java.util.Date() + "\n");
                fw.write(" Ejercicio:        2025\n");
                fw.write("------------------------------------------------------------------------------------\n\n");

                // Bloque columna HEADER
                String formato = "%-15s %-15s %-30s %-12s %-10s\n";
                fw.write(String.format(formato, "EXPEDIENTE", "CLIENTE", "UBICACIÓN", "IMPORTE", "ESTADO"));
                fw.write("------------------------------------------------------------------------------------\n");

                // Bloque DETAIL (Bucles)
                for (int i = 0; i < totalRegistros; i++) {
                    String exp      = (String) modeloTablaAlquileres.getValueAt(i, 1);
                    String cli      = (String) modeloTablaAlquileres.getValueAt(i, 2);
                    String ubic     = (String) modeloTablaAlquileres.getValueAt(i, 4);
                    String precio   = (String) modeloTablaAlquileres.getValueAt(i, 5);
                    String estado   = (String) modeloTablaAlquileres.getValueAt(i, 6);

                    // Cálculos
                    double precioValor = 0;
                    try {
                        String precioLimpio = precio.replace("€", "").replace(",", ".").trim();
                        precioValor = Double.parseDouble(precioLimpio);
                        totalImporte += precioValor;
                    } catch (Exception e) {}

                    if ("Pagado".equalsIgnoreCase(estado)) {
                        contPagados++;
                    } else {
                        // Si no está pagado, sumamos a la deuda
                        totalDeuda += precioValor;
                    }



                    fw.write(String.format(formato, exp, cli, ubic, precio, estado));
                }

                contNoPagados = totalRegistros - contPagados;

                fw.write("------------------------------------------------------------------------------------\n\n");

                // Bloque SUMMARY
                fw.write("RESUMEN FINAL:\n");
                fw.write("--------------\n");
                fw.write(String.format(" Total Registros:     %d\n", totalRegistros));
                fw.write(String.format(" Meses Amortizados:   %d\n", contPagados));
                fw.write(String.format(" Meses No Pagados:    %d\n", contNoPagados));
                fw.write(String.format(" Volumen Total:       %.2f €\n", totalImporte));
                fw.write(String.format(" Deuda Pendiente:     %.2f €\n", totalDeuda));

                // Bloque FOOTER
                fw.write("\n\n Informe generado por el sistema.\n");

                // Fin
                JOptionPane.showMessageDialog(this, "Informe generado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                try { Desktop.getDesktop().open(archivo); } catch (Exception e) {}

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Configuración de tablas
     */
    private void configurarTablaDesglose() {
        String[] col = {"Fecha Cuota", "Expediente", "Cliente", "DNI", "Ubicación", "Importe", "Estado"};
        modeloTablaAlquileres = new DefaultTableModel(col, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            } // Solo lectura
        };
        tablaAlquileres.setModel(modeloTablaAlquileres);
        tablaAlquileres.setRowHeight(25);
        tablaAlquileres.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Anchos de columna
        fijarAnchoColumna(tablaAlquileres, 0, 90);
        fijarAnchoColumna(tablaAlquileres, 1, 90);
        fijarAnchoColumna(tablaAlquileres, 2, 120);
        fijarAnchoColumna(tablaAlquileres, 3, 90);
        fijarAnchoColumna(tablaAlquileres, 4, 200);
        fijarAnchoColumna(tablaAlquileres, 5, 80);
        fijarAnchoColumna(tablaAlquileres, 6, 100);

        // Renderizador para colorear el Estado (Verde/Rojo)
        tablaAlquileres.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = (String) value;
                c.setFont(c.getFont().deriveFont(Font.BOLD));

                if ("Pagado".equalsIgnoreCase(estado)) {
                    c.setForeground(new Color(0, 150, 0)); // Verde
                } else if ("Impagado".equalsIgnoreCase(estado) || "Pendiente".equalsIgnoreCase(estado)) {
                    c.setForeground(Color.RED); // Rojo
                } else {
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
    }

    private void rellenarTablaDesglose(List<Alquiler> lista) {
        modeloTablaAlquileres.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        for (Alquiler a : lista) {
            modeloTablaAlquileres.addRow(new Object[]{
                    sdf.format(a.getFechaMes()),
                    a.getNumeroExpediente(),
                    a.getNombreCliente(),
                    a.getDniCliente(),
                    a.getInmuebleObj().getUbicacion(),
                    a.getPrecioMes() +
                            " €",
                    a.getEstadoMes()
            });
        }
    }

    private void configurarTablaInmuebles() {
        String[] col = {"ID", "Ref", "Ubicación", "Metros", "Hab.", "Baños", "Precio"};
        modeloTablaInmuebles = new DefaultTableModel(col, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaInmuebles.setModel(modeloTablaInmuebles);
        fijarAnchoColumna(tablaInmuebles, 0, 40);
        fijarAnchoColumna(tablaInmuebles, 2, 300);
    }

    private void cargarTodosLosInmuebles() {
        InmuebleDao dao = new InmuebleDao();
        List<Inmueble> todos = dao.obtenerTodos();
        modeloTablaInmuebles.setRowCount(0);
        for (Inmueble i : todos) {
            modeloTablaInmuebles.addRow(new Object[]{
                    i.getIdInmueble(), i.getCodigoReferencia(), i.getUbicacion(),
                    i.getMetrosCuadrados(), i.getNumHabitaciones(), i.getNumBanos(), i.getPrecioMensual() + "€"
            });
        }
    }

    private void rellenarTablaInmuebles(List<Alquiler> listaAlquileres) {
        modeloTablaInmuebles.setRowCount(0);
        // Usamos un Set para no repetir casas (si un cliente tiene 2 contratos en la misma)
        java.util.Set<Integer> inmueblesProcesados = new java.util.HashSet<>();

        for (Alquiler a : listaAlquileres) {
            Inmueble i = a.getInmuebleObj();
            if (i != null && !inmueblesProcesados.contains(i.getId())) {
                modeloTablaInmuebles.addRow(new Object[]{
                        i.getId(),
                        i.getCodigoReferencia(),
                        i.getUbicacion(),
                        i.getMetros(),
                        i.getHabitaciones(),
                        i.getBanos(),
                        i.getPrecioMensual() + " €"
                });
                inmueblesProcesados.add(i.getId());
            }
        }
    }

    /**
     * Métodos auxiliares
     *
     * Aplicamos un estilo personalizado a las tablas
     *
     */
    private void personalizarTabla(JTable tabla) {
        if (tabla == null) return;

        JTableHeader header = tabla.getTableHeader();
        header.setPreferredSize(new Dimension(0, 35));
        header.putClientProperty("FlatLaf.style", "background: #f2f2f2; font: bold 13; separatorColor: #f2f2f2; bottomSeparatorColor: #0f0f0f");
        header.setReorderingAllowed(false);

        Container parent = tabla.getParent();
        if (parent != null && parent.getParent() instanceof JScrollPane) {
            JScrollPane scroll = (JScrollPane) parent.getParent();
            scroll.putClientProperty("FlatLaf.style", "background: #ffffff");
            scroll.setBorder(new FlatLineBorder(new Insets(0, 0, 0, 0), new Color(220, 220, 220), 1, 15));
            scroll.getViewport().setBackground(Color.WHITE);
        }
    }
    /**
     * Cambiamos la vista activa en el panel central usando CardLayout
     *
     */
    private void cambiarVista(String nombre) {
        ((CardLayout) panelContenido.getLayout()).show(panelContenido, nombre);
    }

    /**
     * Gestionamos el estado visual de los botones del menú lateral
     * Desactiva todos y activa solo el que se ha pulsado
     *
     */
    private void actualizarEstiloPestanas(BotonMenu botonPulsado) {
        if (buttonAlquileres != null) ((BotonMenu) buttonAlquileres).setActivo(false);
        if (buttonInmuebles != null) ((BotonMenu) buttonInmuebles).setActivo(false);

        if (botonPulsado != null) {
            botonPulsado.setActivo(true);
        }
    }
    /**
     * Establece el ancho de una columna específica en la tabla
     *
     */
    private void fijarAnchoColumna(JTable tabla, int columnaIndex, int ancho) {
        if (columnaIndex < tabla.getColumnCount()) {
            tabla.getColumnModel().getColumn(columnaIndex).setPreferredWidth(ancho);
        }
    }

    /**
     * Método requerido por el Diseñador UI de IntelliJ para inicializar componentes especiales
     */
    private void createUIComponents() {
        buttonAlquileres = new BotonMenu("Búsqueda alquiler");
        buttonInmuebles = new BotonMenu("Listado inmuebles");
    }
}