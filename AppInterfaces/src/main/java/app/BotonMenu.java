package app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

/**
 * Esta clase personaliza el botón del menú lateral
 * <p>
 * Creamos un botón que tiene forma de pestaña un degradado de color
 * turquesa y blanco y cambia cuando pasas el ratón por encima
 *
 * @author Bego
 */
public class BotonMenu extends JButton {


    // El color turquesa y blanco para el degradado
    private final Color COLOR_INICIO = new Color(86, 200, 192);
    private final Color COLOR_FIN = new Color(253, 253, 253);

    // Colores del texto.
    // Gris claro cuando está inactivo,negro cuando se activa
    private final Color TEXTO_NORMAL = new Color(240, 240, 240);
    private final Color TEXTO_ACTIVO = Color.BLACK;


    // 'activo' es true si hemos hecho clic y estamos en esa sección
    private boolean activo = false;

    // 'hover' es true si el ratón está pasando por encima
    private boolean hover = false;

    /**
     * Contructor que crea el botón
     */
    public BotonMenu(String texto) {
        super(texto);

        // Le quitamos el formato estándar para pintarlo nosotros
        setContentAreaFilled(false); // Sin fondo gris
        setFocusPainted(false);      // Sin recuadro de "foco" al hacer click
        setBorderPainted(false);     // Sin bordes de línea
        setCursor(new Cursor(Cursor.HAND_CURSOR)); // Que salga la manita al pasar el ratón

        // El texto va en el centro, pero le damos 10px a los lados  para que respire
        setHorizontalAlignment(SwingConstants.CENTER);
        setBorder(new EmptyBorder(0, 10, 0, 10));

        // Usamos nuestra fuente
        setFont(new Font("Century Gothic", Font.BOLD, 16));
        setForeground(TEXTO_NORMAL);

        // Le damos reacción al botón cuando pasamos el ratón por encima
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;  // El ratón está pasando por encima
                repaint();     // Muestra el color definido
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false; // El ratón se ha salido
                repaint();     // Vuelve al color normal
            }
        });
    }

    /**
     * Aquí dibujamos la forma del botón con la ayuda de 'Graphics'
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        // Activamos KEY_ANTIALIASING para que las curvas se vean suaves y sin pixelar
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Pintamos si el botón está seleccionado si el ratón está encima
        if (activo || hover) {

            //Preparamos para pintar el degradado
            GradientPaint gradiente = new GradientPaint(0, 0, COLOR_INICIO, getWidth(), 0, COLOR_FIN);
            g2.setPaint(gradiente);

            // Dibujamos la silueta de la pestaña
            Path2D.Float forma = new Path2D.Float();
            int radio = 30; // Cuánto se curva la esquina

            // Hacemos la forma 1 píxel más ancha para que no quede una línea blanca fea a la derecha
            int anchoExtra = getWidth() + 1;

            // Trazamos la linea de la forma del botón
            forma.moveTo(anchoExtra, 0);          // Arriba derecha
            forma.lineTo(radio, 0);               // Línea superior
            forma.quadTo(0, 0, 0, radio);         // Curva arriba izq
            forma.lineTo(0, getHeight() - radio); // Bajada vertical
            forma.quadTo(0, getHeight(), radio, getHeight()); // Curva abajo izq
            forma.lineTo(anchoExtra, getHeight());// Línea inferior
            forma.closePath();

            // Rellenamos la forma con el color
            g2.fill(forma);

            // Si hay fondo, el texto debe ser negro para que se lea bien
            setForeground(TEXTO_ACTIVO);

        } else {
            // Si está inactivo, fondo transparente y texto claro
            setForeground(TEXTO_NORMAL);
        }

        // Llamamos a super para que pinte el texto del botón encima de nuestro dibujo
        super.paintComponent(g);
    }

    /**
     * Método para encender o apagar el botón
     * Lo usamos cuando cambiamos de pantalla para dejar marcada la pestaña seleccionada
     */
    public void setActivo(boolean b) {
        this.activo = b;
        repaint(); // Repintamos para ver el cambio
    }
}