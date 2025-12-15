package app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Ventana de acceso inicial que pide el nombre del cliente para buscar sus datos en la base de datos
 * Si lo encuentra, le deja pasar a la Ventana Principal. Si no, le avisa.
 *
 * @author Bego
 */
public class VentanaLogin extends JFrame {


    /**
     * Componentes de la pantalla
     */
    private JPanel panelFondo;
    private JLabel labelTitulo;
    private JTextField txtNombre;
    private JButton btnBuscar;

    /**
     * Constructor de la pantalla
     */
    public VentanaLogin() {
        // Configuración básica de la ventana
        super(""); //Sin nombre para que se mimetice con la pantalla
        setContentPane(panelFondo);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null); // Esto la centra en la pantalla
        setResizable(false);         // Que no le cambien el tamaño para no deformar la imagen

        // Le damos color a la barra de título
        getRootPane().putClientProperty("JRootPane.titleBarBackground", new Color(253, 253, 253));

        // Le damos estilo redondeado y márgenes internos  al campo de texto para que el texto no se pegue a los bordes
        txtNombre.putClientProperty("FlatLaf.style", "arc: 15; margin: 5,10,5,10");
        txtNombre.putClientProperty("JTextField.placeholderText", "Ingrese Nombre del Cliente...");

        // SI pulsas 'enter' también busca sin necesidad de usar el ratón
        txtNombre.addActionListener(e -> buscarYEntrar());

        // Cambiamos el cursor a una manita cuando pase por encima del botón
        btnBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Le damos estilo redondeado, negrita y colores personalizados
        btnBuscar.putClientProperty("FlatLaf.style",
                "arc: 30; " +
                        "margin: 8,20,8,20; " +
                        "font: bold 14 'Century Gothic'; " +

                        // Color normal
                        "background: #FFFFFF; " +
                        "foreground: #272727; " +

                        // Color al pasar el ratón
                        "hoverBackground: #56C8C0; " +
                        "hoverForeground: #FFFFFF");

        // Cuando clicamos el botón llamamos al método que busca
        btnBuscar.addActionListener(e -> buscarYEntrar());

        // Esto hace que cuando la ventana se termine de abrir
        // aparezca el cursor parpadeando en el campo de texto
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtNombre.requestFocusInWindow();
            }
        });
    }

    /**
     * Este método se encarga de coger el nombre escrito, buscarlo y decidir
     * si abrimos la aplicación o mostramos un error.
     */
    private void buscarYEntrar() {
        // Cogemos el texto y le quitamos los espacios que sobren a los lados
        String texto = txtNombre.getText().trim();

        // Validación. Si no ha escrito nada, le reñimos
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, escribe un nombre para buscar.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Preparamos la ventana principal
        VentanaPrincipal v = new VentanaPrincipal();

        // Le pedimos a la ventana principal que intente buscar a ese cliente
        // El método 'iniciarFiltroCliente' busca en la BBDD y rellena las tablas
        // Nos devuelve TRUE si encontró algo, o FALSE si no encontro nada
        boolean encontrado = v.iniciarFiltroCliente(texto);

        if (encontrado) {
            // Si encuentra datos mostramos la ventana  y cerramos esta ventana de login
            v.setVisible(true);
            this.dispose();
        } else {
            // Si no, mostramos un aviso y nos quedamos aquí para que lo intente de nuevo.
            JOptionPane.showMessageDialog(this,
                    "No se encontraron datos con el nombre: " + texto,
                    "Sin resultados",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Método especial para crear componentes personalizados
     * Aquí es donde se configura el panel de fondo para colocar una imagen
     */
    private void createUIComponents() {
        panelFondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                // Primero se pinta normal
                super.paintComponent(g);

                // Luego cargamos la imagen de fondo
                java.net.URL url = getClass().getResource("/ImagenFinalLogin.jpg");

                if (url != null) {
                    // Si la imagen existe, la dibujamos estirándola para que ocupe todo el panel
                    Image img = new ImageIcon(url).getImage();
                    g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Si no la encuentra, imprimimos un error en la consola para saberlo
                    System.err.println("No encuentro la imagen: /ImagenFinalLogin.jpg");
                }
            }
        };
    }
}