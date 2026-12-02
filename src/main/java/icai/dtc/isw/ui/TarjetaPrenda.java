package icai.dtc.isw.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import icai.dtc.isw.Prenda;


// Una tarjeta del armario como panel - se puede ver la foto arriba y nombre y datos debajo
public class TarjetaPrenda extends JPanel {

    // tamaños maximos foto
    private static final int ANCHO_FOTO = 170; 
    private static final int ALTO_FOTO = 200;
    private static final int REDONDEO = 24; // cuanto voy a redondear las esquinas (cuadricula con bordes redondeados para mayor limpieza)

    private final Prenda prenda; // la prenda que dibuja esta tarjeta
    private final JVentana ventana; // para avisarle cuando se hace clic
    private boolean seleccionada = false; // true = dibuja el borde rosa

    public TarjetaPrenda(Prenda prenda, JVentana ventana) {
        this.prenda = prenda;
        this.ventana = ventana;

        setLayout(new BorderLayout(0, 6));
        setOpaque(false); // sin fondo cuadrado, voy a pintar otro fondo con esquinas redondeadas directamente
        setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8)); // margen por dentro
        setPreferredSize(new Dimension(190, 280)); // tamaño fijo cuadricula
        setCursor(new Cursor(Cursor.HAND_CURSOR)); // manita al pasar por encima

        add(crearZonaFoto(), BorderLayout.CENTER);
        add(crearTextos(), BorderLayout.SOUTH);


        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    TarjetaPrenda.this.ventana.abrirDetallePrenda(TarjetaPrenda.this.prenda); // doble clic - abre la tarjeta con detalles
                } else {
                    TarjetaPrenda.this.ventana.seleccionarPrenda(TarjetaPrenda.this.prenda); // un clic - la selecciona
                }
            }
        });
    }

    // la foto con el corazon de favorito flotando encima, arriba a la izquierda de la tarjeta
    private JPanel crearZonaFoto() {
        JPanel zona = new JPanel(new BorderLayout()) {
            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                if (prenda.isEsFavorito()) {
                    dibujarCorazon(g, 12, 8);
                }
            }
        };
        zona.setOpaque(false);
        zona.add(crearFoto(), BorderLayout.CENTER);
        return zona;
    }

    // Foto de la prenda ESCALADA, SIN QUE SE DEFORME RESPECTO LA ORIGINAL (si no hay, pone no_pic.jpg)
    private JLabel crearFoto() {
        JLabel lblFoto = new JLabel("Sin foto", SwingConstants.CENTER); // por si no carga la foto de resources 
        lblFoto.setFont(Tema.getInstancia().fuenteNormal);
        lblFoto.setForeground(Tema.GRIS_TEXTO);

        ImageIcon icono = null; // la imagen que se va a pintar
        if (prenda.getRutaFoto() != null) {
            icono = new ImageIcon(prenda.getRutaFoto()); // cargar la foto de la prenda
        }
        if (icono == null || icono.getIconWidth() <= 0) { // no hay foto o no se ha podido cargar
            URL urlNoFoto = getClass().getResource("/no_pic.jpg"); // busca la foto por defecto si no existe imagen en resources
            if (urlNoFoto != null) { // si la foto existe la pone
                icono = new ImageIcon(urlNoFoto);
            }
        }

        if (icono != null && icono.getIconWidth() > 0) { // solo si hay una imagen valida (width > 0)
            double escala = Math.min((double) ANCHO_FOTO / icono.getIconWidth(), (double) ALTO_FOTO / icono.getIconHeight()); // calculo de cuanto hay que encoger, el ancho o alto de la foto entre los limites impuestos
            int anchoNuevo = (int) (icono.getIconWidth() * escala);
            int altoNuevo = (int) (icono.getIconHeight() * escala);
            Image imagen = icono.getImage().getScaledInstance(anchoNuevo, altoNuevo, Image.SCALE_SMOOTH);
            lblFoto.setText(""); // quito el texto de sin foto
            lblFoto.setIcon(new ImageIcon(imagen)); // pongo la nueva imagen
        }
        return lblFoto;
    }

    // Nombre en negrita y debajo tipo y color
    private JPanel crearTextos() {
        JPanel panelTextos = new JPanel();
        panelTextos.setLayout(new BoxLayout(panelTextos, BoxLayout.Y_AXIS));
        panelTextos.setOpaque(false); // transparente, antes lo puse blanco pero ahora quiero que se vea el fondo de la tarjeta redondeada crema
        panelTextos.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JLabel lblNombre = new JLabel(prenda.getNombre());
        lblNombre.setFont(Tema.getInstancia().crearFuente(Font.BOLD, 14));
        lblNombre.setForeground(Tema.BURDEOS);

        JLabel lblDatos = new JLabel(prenda.getTipo() + " - " + prenda.getColor());
        lblDatos.setFont(Tema.getInstancia().fuenteNormal);
        lblDatos.setForeground(Tema.GRIS_TEXTO);

        // fila con el nombre a la izquierda y un punto rosa al lado si la prenda no se esta usando
        JPanel filaNombre = new JPanel(new BorderLayout(6, 0));
        filaNombre.setOpaque(false);
        filaNombre.setAlignmentX(Component.LEFT_ALIGNMENT); // alineada a la izquierda como los otros textos
        filaNombre.add(lblNombre, BorderLayout.CENTER);
        if (ventana != null && ventana.estaSinUsar(prenda)) { // si no esta en ningun outfit puntito rosa
            filaNombre.add(crearPuntoSinUsar(), BorderLayout.EAST);
        }
        panelTextos.add(filaNombre);
        panelTextos.add(lblDatos);

        return panelTextos;
    }

    // puntito rosa que avisa de que la prenda no esta en ningun outfit, con texto al pasar el raton
    private JPanel crearPuntoSinUsar() {
        JPanel punto = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordes suaves
                g2.setColor(Tema.ROSA);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1); // circulo del tamaño del panel
                g2.dispose();
            }
        };
        punto.setOpaque(false);
        punto.setPreferredSize(new Dimension(12, 12)); // 12 px de diametro
        punto.setToolTipText("Sin usar en outfits");

        JPanel contenedor = new JPanel(new java.awt.GridBagLayout()); // centra el punto en vertical con el nombre
        contenedor.setOpaque(false);
        contenedor.add(punto);
        return contenedor;
    }

    // Dibujo un fondo para la tarjeta en color crema, esquinas redondeadas
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); // copia 
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordes suaves
        g2.setColor(Tema.CREMA_CLARO);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, REDONDEO, REDONDEO); // cuadrado esquinas redondeadas
        if (seleccionada) {
            g2.setColor(Tema.ROSA); // si la tarjeta esta seleccionada
            g2.setStroke(new BasicStroke(3)); // ajustes anchura borde 
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, REDONDEO, REDONDEO); // borde rosa alrededor
        }

        g2.dispose();
    }

    // circulo blanco con el corazon burdeos dentro, en la posicion x, y
    private void dibujarCorazon(Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int diametro = 36; // tamaño del circulo blanco
        g2.setColor(new Color(246, 237, 232));
        g2.fillOval(x, y, diametro, diametro);

        g2.setColor(Tema.BURDEOS);
        g2.setFont(new Font("SansSerif", Font.BOLD, 22)); // tamaño del corazon
        FontMetrics medidas = g2.getFontMetrics();
        int xTexto = x + (diametro - medidas.stringWidth("♥")) / 2; // centrado horizontal
        int yTexto = y + (diametro - medidas.getHeight()) / 2 + medidas.getAscent(); // centrado vertical
        g2.drawString("♥", xTexto, yTexto);
        g2.dispose();
    }

    // Marca la tarjeta con borde en rosita si está seleccionada
    public void setSeleccionada(boolean seleccionada) {
        this.seleccionada = seleccionada; // me guardo si esta marcada (true o false) para dibujar o quitar el borde
        repaint(); // vuelvo a dibujar la tarjeta
    }

    public Prenda getPrenda() {
        return prenda;
    }
}