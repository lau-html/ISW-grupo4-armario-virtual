package icai.dtc.isw.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

// Este es el TEMA de dressB:
// Incluye sus colores, fuentes y estilos de botones y tarjetas (centralización de los métodos de creación de los componentes de la UI)
// Incorporo el patron tipo Singleton: una sola instancia para toda la app
// La app necesita una única fuente de colores y fuentes, accesible desde todas las ventanas, no aislado

public class Tema {

    private static Tema instanciaTema; // la unica instancia
    private static final Font FUENTE_NORMAL_DMSANS = cargarFuente("/DMSans_18pt-Medium.ttf");
    private static final Font FUENTE_BOLD_DMSANS = cargarFuente("/DMSans_18pt-Bold.ttf");
    private static final Font FUENTE_GASOEK = cargarFuente("/GasoekOne-Regular.ttf"); // la del logo

    // colores de la app 
    public static final Color CREMA = new Color(251, 246, 241); // fondo
    public static final Color CREMA_CLARO = new Color(255, 251, 248); // fondo de las tarjetas y recuadros, mas claro que CREMA
    public static final Color ROSA = new Color(220, 135, 202); // "dress" del logo y selección
    public static final Color BURDEOS = new Color(87, 6, 45); // "B" del logo, botones y títulos
    public static final Color LIMA = new Color(225, 236, 159); // detalles
    public static final Color GRIS_TEXTO = new Color(120, 110, 115); // textos secundarios
    public static final Color GRIS_BOTON = new Color(238, 238, 238); // fondo botones de filtrado
    public static final Color TEXTO_OSCURO = new Color(40, 40, 40); // texto botones de filtrado

    // fuentes de la app (letras normales), son publicas para poder acceder desde fuera
    public final Font fuenteNormal = crearFuente(Font.PLAIN, 14);
    public final Font fuenteNegrita = crearFuente(Font.BOLD, 13);
    public final Font fuenteTitulo = crearFuenteTitulo(15); // Gasoek One a tamaño 15 para titulos
    public final Font fuenteTituloSec = crearFuenteTituloSec(15);
    

    private Tema() {
        // constructor privado para que nadie cree otra instancia - Singleton
        // PONGO AJUSTES DICIENDO QUE TODOS LOS MANELES LOS VOY A PINTAR ASI -> 
        // LOS PONGO AQUI PARA QUE SALGA CUALQUIER AVISO SIEMPRE CON ESTOS AJUSTES, AL SER EL CONSTRUCTOR DE TEMA LO PRIMERO VISUAL QUE SE VA A EJECUTAR
        UIManager.put("OptionPane.background", CREMA); // fondo crema en todos los avisos
        UIManager.put("Panel.background", CREMA); // y en los paneles que llevan dentro (botones)
        UIManager.put("OptionPane.messageForeground", BURDEOS); // texto burdeos
        UIManager.put("OptionPane.messageFont", fuenteNormal); // letra DM Sans
    }

    // devuelve siempre la misma instancia (la crea la primera vez y nadie más puede crear otra) - Singleton
    public static Tema getInstancia() {
        if (instanciaTema == null) {
            instanciaTema = new Tema();
        }
        return instanciaTema;
    }

    public Font crearFuente(int estilo, float tamano) {
        Font fuentePrincipal; // la fuente basica de la que parto para guardar estilo/tamaño
        if (estilo == Font.BOLD) {
            fuentePrincipal = FUENTE_BOLD_DMSANS; // negrita
        } else {
            fuentePrincipal = FUENTE_NORMAL_DMSANS; // normal
        }
        return fuentePrincipal.deriveFont(Font.PLAIN, tamano); // el grosor ya lo da el archivo
    }

    public Font crearFuenteTitulo(float tamano) {
        return FUENTE_GASOEK.deriveFont(Font.PLAIN, tamano);
    }

    public Font crearFuenteTituloSec(float tamano) {
        Map<TextAttribute, Object> atributos = new HashMap<>(); // guardo ajustes extra a la fuente (le quiero meter separacion)
        atributos.put(TextAttribute.TRACKING, 0.04); // separación entre letras (un 4% del tamaño)
        return FUENTE_GASOEK.deriveFont(Font.PLAIN, tamano).deriveFont(atributos); // primero tamaño y luego separación

    }

    private static Font cargarFuente(String rutaFuente) {
        try (InputStream fuente = Tema.class.getResourceAsStream(rutaFuente)) {
            if (fuente == null) {
                System.out.println("No se encontró la fuente " + rutaFuente + ", se usará SansSerif");
                return new Font("SansSerif", Font.PLAIN, 12);
            }
            return Font.createFont(Font.TRUETYPE_FONT, fuente);
        }

        catch (IOException | FontFormatException e) {
            System.out.println("No se pudo cargar la fuente " + rutaFuente + ", se usará SansSerif");
            return new Font("SansSerif", Font.PLAIN, 12); // fuente de reserva (si falla te muestra sansSerif y ya)
        }
    }

    // boton con el estilo de dressB (fondo burdeos y letra crema)
    public JButton crearBoton(String texto) {
        JButton boton = new BotonRedondeado(texto,20);
        boton.setBackground(BURDEOS);
        boton.setForeground(CREMA);
        boton.setFont(fuenteNegrita);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return boton;
    }

    // boton de filtrado: lima con letra burdeos, o rosa con letra crema si es el que esta activo
    public JButton crearBotonFiltrado(String texto, boolean activo) {
        JButton boton = new BotonRedondeado(texto,30);
        boton.setFont(fuenteNegrita);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        if (activo) { // el filtro seleccionado es rosa
            boton.setBackground(ROSA);
            boton.setForeground(CREMA);
        } else { // los demas (no seleccionados)
            boton.setBackground(LIMA);
            boton.setForeground(BURDEOS);
        }
        return boton;
    }

    // tarjeta basica: panel con borde rosa y un titulo (la foto y el resto se anaden luego)
    public JPanel crearTarjeta(String titulo) {
        JPanel tarjeta = new JPanel(new java.awt.BorderLayout());
        tarjeta.setBackground(CREMA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROSA, 2),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(fuenteNegrita);
        lblTitulo.setForeground(BURDEOS);
        tarjeta.add(lblTitulo, java.awt.BorderLayout.SOUTH);
        return tarjeta;
    }

    // etiqueta
    public JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto); // crear etiqueta con el texto que le pasas
        etiqueta.setFont(fuenteNormal); // fuente de Tema preset
        etiqueta.setForeground(BURDEOS); // color de texto
        return etiqueta; // la devuelve ya con estilo app
    }

    // etiqueta negrita
    public JLabel crearEtiquetaNegrita(String texto) {
        JLabel etiqueta = crearEtiqueta(texto);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD)); 
        return etiqueta; 
    }

    // leyenda con el circulito rosa y el texto, explica que significa el punto de las tarjetas
    public JLabel crearLeyendaSinUsar() {
        JLabel leyenda = crearEtiqueta("Sin usar en outfits: la prenda no está en ningún outfit");
        leyenda.setForeground(GRIS_TEXTO); // gris suave, es una nota
        leyenda.setIconTextGap(8); // espacio entre el circulo y el texto 
        leyenda.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4)); // dejo un poco de margen para que no se corte la letra
        leyenda.setIcon(new Icon() { // icono dibujado a mano: un circulo rosa de 12 px
            @Override
            public int getIconWidth() {
                return 12;
            }

            @Override
            public int getIconHeight() {
                return 12;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordes suaves
                g2.setColor(ROSA);
                g2.fillOval(x, y, 12, 12);
                g2.dispose();
            }
        });
        return leyenda;
    }

    public void estilizarDesplegable(JComboBox<?> desplegable) { // el <?> significa que sirve para cualquier tipo de jcombobox (cualquier tipo de desplegable)
        desplegable.setFont(fuenteNormal); // fuente de Tema en los desplegables
        desplegable.setForeground(BURDEOS); // color del texto burdeos dentro del desplegable
    }

    public void estilizarOpcionMenu(JMenuItem opcion) { // para las opciones de los menus desplegables
    opcion.setOpaque(true); 
    opcion.setBackground(CREMA); 
    opcion.setForeground(BURDEOS); 
    opcion.setFont(fuenteNormal); 
    }

    public void estilizarCasilla(JCheckBox casilla) { // para las casillas de marcar
        casilla.setOpaque(false); 
        casilla.setForeground(BURDEOS); 
        casilla.setFont(fuenteNormal);
        casilla.setFocusPainted(false); // sin recuadro d foco
    }

    public void estilizarCampoTexto(JTextField campo) { // para los campos de escribir (y contraseñas)
        campo.setFont(fuenteNormal); 
        campo.setForeground(BURDEOS);
        campo.setBackground(CREMA_CLARO); // fondo claro (como las tarjetas, sin ser blanco del todo)
        campo.setCaretColor(BURDEOS); // cursor burdeos
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 225, 218)), // borde suave
                BorderFactory.createEmptyBorder(4, 8, 4, 8))); // aire por dentro para dejar espacio visual
    }

    private ImageIcon iconoLogo() {
        java.net.URL url = Tema.class.getResource("/Logo_dressB_.png"); // busca la imagen en resources
        if (url == null) {
            return null; // si no la encuentra, el aviso sale con el icono normal y no se rompe nada
        }
        ImageIcon original = new ImageIcon(url);
        int alto = 48;
        int ancho = original.getIconWidth() * alto / original.getIconHeight(); // mantengo la proporción de la imagen
        return new ImageIcon(original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
    }

    public void mostrarAviso(Component padre, String mensaje, String titulo, int tipo) { // avisos con el boton de Tema
        JButton boton = crearBoton("Aceptar"); 
        JOptionPane aviso = new JOptionPane(mensaje, tipo, JOptionPane.DEFAULT_OPTION, iconoLogo(), new Object[] {boton}, boton); // aviso con el boton
        JDialog dialogo = aviso.createDialog(padre, titulo); // ventana del aviso
        boton.addActionListener(e -> dialogo.dispose()); // cerrar al pulsar aceptar
        dialogo.setVisible(true); // mostrar
    }


    // BOTON REDONDEADO QUE SE PONE DEL COLOR DEL BOTON QUE HAGA, LO LLAMARE DIRECTAMENTE DESDE CREAR BOTON PARA QUE SE APLIQUE A TODOS LOS BOTONES DE LA APP
    private static class BotonRedondeado extends JButton {
        private final int radio; // cuanto se redondean las esquinas

        BotonRedondeado(String texto, int radio) {
            super(texto);
            this.radio = radio;
            setContentAreaFilled(false); // quito el fondo cuadrado por defecto
            setOpaque(false); // xra que se vean las esquinas
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); // copia 
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordes suaves
            g2.setColor(getBackground()); // el color que se le ponga al boton al crearlo
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio); // fondo redondeado
            g2.dispose();
            super.paintComponent(g); // pinta el texto encima
        }
    }


    public boolean confirmar(Component padre, String mensaje, String titulo) { // pregunta Si/No con botones de Tema, devuelve true si pulsa Si (sirve principalmente para editar y confirmaciones)
        JButton si = crearBoton("Sí");
        JButton no = crearBoton("No"); 
        JOptionPane aviso = new JOptionPane(mensaje, JOptionPane.WARNING_MESSAGE, JOptionPane.DEFAULT_OPTION, iconoLogo(), new Object[] {si, no}, no); // aviso con los dos botones, el "no" por defecto!
        JDialog dialogo = aviso.createDialog(padre, titulo); // ventana del aviso
        boolean[] resultado = {false}; // guarda la respuesta, si pulsas si va a guardar y si no, cierra pero no guarda nada, se almacena para poder dar a la parte logica que hacer por dentro
        si.addActionListener(e -> { resultado[0] = true; dialogo.dispose(); }); 
        no.addActionListener(e -> dialogo.dispose()); 
        dialogo.setVisible(true); // se muestra y espera respuesta
        return resultado[0]; // true o false
    }

    public String elegirOpcion(Component padre, String mensaje, String titulo, Object[] opciones) { // desplegable con Aceptar/Cancelar, devuelve la opcion elegida o null si cancela
        JComboBox<Object> desplegable = new JComboBox<>(opciones); // desplegable con las opciones
        estilizarDesplegable(desplegable); 
        JButton aceptar = crearBoton("Aceptar"); 
        JButton cancelar = crearBoton("Cancelar"); 
        JOptionPane panel = new JOptionPane(new Object[] {mensaje, desplegable}, JOptionPane.QUESTION_MESSAGE, JOptionPane.DEFAULT_OPTION, iconoLogo(), new Object[] {aceptar, cancelar}, aceptar); // mensaje, desplegable y botones, aceptar x defecto
        JDialog dialogo = panel.createDialog(padre, titulo); // ventana
        String[] elegida = {null}; // guarda lo elegido para que la logica sepa q hacer
        aceptar.addActionListener(e -> { elegida[0] = (String) desplegable.getSelectedItem(); dialogo.dispose(); }); 
        cancelar.addActionListener(e -> dialogo.dispose()); // Cancelar -> cierra y se queda en null
        dialogo.setVisible(true); // se muestra y espera
        return elegida[0]; // la opcion o null
    }

    public String pedirTexto(Component padre, String mensaje, String titulo) { // pide que escribas un texto con Aceptar/Cancelar, devuelve lo escrito o null si cancela -> HECHO PPALMENTE PARA NOMBRAR OUTFITS
        JTextField campo = new JTextField(20); // caja dnd escribes
        estilizarCampoTexto(campo);
        JButton aceptar = crearBoton("Aceptar"); 
        JButton cancelar = crearBoton("Cancelar"); 
        JOptionPane panel = new JOptionPane(new Object[] {mensaje, campo}, JOptionPane.QUESTION_MESSAGE, JOptionPane.DEFAULT_OPTION, iconoLogo(), new Object[] {aceptar, cancelar}, aceptar); // mensaje, caja donde escribes y botones
        JDialog dialogo = panel.createDialog(padre, titulo); // ventana
        String[] escrito = {null}; // guarda lo escrito, null = nada
        aceptar.addActionListener(e -> { escrito[0] = campo.getText(); dialogo.dispose(); }); // Aceptar -> guarda el texto y cierra
        cancelar.addActionListener(e -> dialogo.dispose()); // Cancelar -> cierra y se queda en null
        dialogo.setVisible(true); // se muestra y espera
        return escrito[0]; // el texto o null
    }

    // muestra un formulario dentro de un diálogo con botones Aceptar/Cancelar 
    // devuelve true si el usuario pulsa Aceptar y false si cancela o cierra la ventana
    public boolean mostrarFormulario(Component padre, JPanel contenido, String titulo) {
        JButton aceptar = crearBoton("Aceptar");
        JButton cancelar = crearBoton("Cancelar");

        // JOptionPane con el formulario como mensaje; PLAIN_MESSAGE = sin icono
        JOptionPane panel = new JOptionPane(contenido, JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[] {aceptar, cancelar}, aceptar);

        // convierto el JOptionPane en una ventana (JDialog) con su título, centrada sobre la ventana padre
        JDialog dialogo = panel.createDialog(padre, titulo);

        boolean[] resultado = {false};

        // al pulsar Aceptar -> guardo true y cierro la ventana
        aceptar.addActionListener(e -> { resultado[0] = true; dialogo.dispose(); });
        // al pulsar Cancelar -> cierro y ya
        cancelar.addActionListener(e -> dialogo.dispose());

        dialogo.setVisible(true);
        return resultado[0]; // true si pulso aceptar
    }


}