package app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Ventana de Bienvenida
 * Esta es la primera ventana que se lanza al ejecutar la aplicación y contiene
 * un botón para iniciar el proceso de Login.
 *
 * @author Bego
 */
public class VentanaPortada extends JFrame {
    /**
     * Declaración de variables
     *
     */

    // Panel principal
    private JPanel panelPortada;

    // Botón para acceder a la siguiente pantalla
    private JButton btnEntrar;

    // Variables de los Label, que aunque no se usan en el código , se mantienen porque están en el .form
    private JLabel lblTitulo;
    private JLabel lblTitulo3;

    /**
     * Constructor de la VentanaPortada
     * Configura la ventana, carga los estilos y define los eventos del botón
     */
    public VentanaPortada() {
        // Configuración básica de la ventana
        super(""); // Título vacío para que sse mimetice con la pantalla
        setContentPane(panelPortada);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null); // Centrar en pantalla
        setResizable(false); // Tamaño fijo

        // Personalizamos la barra superior
        getRootPane().putClientProperty("JRootPane.titleBarBackground", new Color(22, 63, 75));

        // Configuración del botón
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Eventos de Ratón (Hover)
        // Cambiamos el tamaño de la fuente cuando el ratón pasa por encima
        btnEntrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // Al entrar: Fuente más grande (28)
                btnEntrar.setFont(new Font("Century Gothic", Font.BOLD, 28));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Al salir: Fuente original (20)
                btnEntrar.setFont(new Font("Century Gothic", Font.BOLD, 20));
            }
        });

        // Acción al hacer clic para Ir al Login
        btnEntrar.addActionListener(e -> {
            // Abrimos la ventana de Login
            new VentanaLogin().setVisible(true);
            // Cerramos esta portada para liberar memoria
            dispose();
        });
    }

    /**
     * Método especial para inicializar componentes personalizados
     *
     */
    private void createUIComponents() {
        panelPortada = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                // Pintado estándar del panel
                super.paintComponent(g);

                // Cargamos imagen de fondo
                java.net.URL url = getClass().getResource("/ImagenFinal.jpg");
                if (url != null) {
                    Image img = new ImageIcon(url).getImage();
                    // Dibujamos la imagen estirándola para ocupar todo el panel
                    g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Si no se encuentra la imagen, se muestra el error
                    System.err.println("Imagen de fondo no encontrada: /ImagenFinal.jpg");
                }
            }
        };
    }

    /**
     * Método principal que arranca toda la aplicación
     * Configura el tema visual y lanza la portada
     *
     */
    public static void main(String[] args) {
        // Configuración global del diseño
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
            // Redondeo global para botones y componentes
            UIManager.put("Button.arc", 30);
            UIManager.put("Component.arc", 30);
        } catch (Exception e) {
            // Si falla la carga , imprimimos el error pero la app mantiene el diseño por defecto
            e.printStackTrace();
        }

        // Arrancar¡mos la interfaz gráfica en el hilo seguro de Swing
        SwingUtilities.invokeLater(() -> new VentanaPortada().setVisible(true));
    }
}