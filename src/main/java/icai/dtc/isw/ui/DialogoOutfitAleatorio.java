package icai.dtc.isw.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Window;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import icai.dtc.isw.CategoriaPrenda;
import icai.dtc.isw.GeneradorOutfit;
import icai.dtc.isw.GestorOutfits;
import icai.dtc.isw.Outfit;
import icai.dtc.isw.Prenda;

//  ventana que muestra un outfit generado con un GeneradorOutfit .
// "Otro" genera uno nuevo y "Guardar outfit" lo guarda con un nombre
public class DialogoOutfitAleatorio extends JDialog {

    private final List<Prenda> armario;
    private final GeneradorOutfit generador; // la estrategia que se usa para generar
    private final Runnable alGuardar;         // para que la ventana principal recargue sus outfits
    private final JPanel panelPrendas = new JPanel();
    private List<Prenda> outfitActual = new ArrayList<>();

    public DialogoOutfitAleatorio(Window padre, List<Prenda> armario, GeneradorOutfit generador, Runnable alGuardar) {
        super(padre, "dressB - Outfit " + generador.getNombre().toLowerCase(), ModalityType.APPLICATION_MODAL);
        this.armario = armario;
        this.generador = generador;
        this.alGuardar = alGuardar;
        Tema tema = Tema.getInstancia();

        setSize(420, 520);
        setLocationRelativeTo(padre);
        getContentPane().setBackground(Tema.CREMA);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Tu outfit de hoy", SwingConstants.CENTER);
        titulo.setFont(tema.crearFuenteTitulo(20));
        titulo.setForeground(Tema.BURDEOS);
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        add(titulo, BorderLayout.NORTH);

        // las prendas van arriba del todo para que las filas no se estiren
        panelPrendas.setLayout(new BoxLayout(panelPrendas, BoxLayout.Y_AXIS));
        panelPrendas.setBackground(Tema.CREMA);
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Tema.CREMA);
        contenedor.add(panelPrendas, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botones.setBackground(Tema.CREMA);
        JButton btnOtro = tema.crearBoton("Otro");
        JButton btnGuardar = tema.crearBoton("Guardar outfit");
        JButton btnCerrar = tema.crearBoton("Cerrar");
        btnOtro.addActionListener(e -> generarYMostrar());
        btnGuardar.addActionListener(e -> guardar());
        btnCerrar.addActionListener(e -> dispose());
        botones.add(btnOtro);
        botones.add(btnGuardar);
        botones.add(btnCerrar);
        add(botones, BorderLayout.SOUTH);

        generarYMostrar();
    }

    // pide un outfit nuevo a la estrategia y lo pinta
    private void generarYMostrar() {
        outfitActual = generador.generar(armario);
        panelPrendas.removeAll();
        if (outfitActual.isEmpty()) {
            JLabel aviso = new JLabel("<html><center>No hay prendas suficientes para crear un outfit.<br>"
                    + "Necesitas al menos una prenda de arriba y una de abajo.</center></html>", SwingConstants.CENTER);
            aviso.setFont(Tema.getInstancia().fuenteNormal);
            aviso.setForeground(Tema.BURDEOS);
            aviso.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
            panelPrendas.add(aviso);
        } else {
            for (Prenda p : outfitActual) {
                panelPrendas.add(crearFila(p));
            }
        }
        panelPrendas.revalidate();
        panelPrendas.repaint();
    }

    // una fila con la foto pequeña, el nombre y el tipo de la prenda
    private JPanel crearFila(Prenda p) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        fila.setBackground(Tema.CREMA);
        JLabel foto = new JLabel();
        if (p.getRutaFoto() != null && new File(p.getRutaFoto()).exists()) {
            Image img = new ImageIcon(p.getRutaFoto()).getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            foto.setIcon(new ImageIcon(img));
        } else {
            foto.setText("[ sin foto ]");
            foto.setForeground(Tema.GRIS_TEXTO);
        }
        fila.add(foto);
        JLabel texto = new JLabel("<html><b>" + p.getNombre() + "</b><br>" + p.getTipo() + "</html>");
        texto.setFont(Tema.getInstancia().fuenteNormal);
        texto.setForeground(Tema.BURDEOS);
        fila.add(texto);
        return fila;
    }

    // guarda el outfit con GestorOutfits, separando las prendas por su categoria
    private void guardar() {
        if (outfitActual.isEmpty()) {
            return;
        }
        if (!SesionUsuario.haySesion()) {
            JOptionPane.showMessageDialog(this, "Debes iniciar sesión para guardar outfits.");
            return;
        }
        String nombre = JOptionPane.showInputDialog(this, "Nombre del outfit:", "Guardar outfit", JOptionPane.QUESTION_MESSAGE);
        if (nombre == null || nombre.trim().isEmpty()) {
            return; // ha cancelado o no ha puesto nombre
        }

        Prenda superior = null;
        Prenda inferior = null;
        Prenda calzado = null;
        List<Prenda> accesorios = new ArrayList<>();
        for (Prenda p : outfitActual) {
            CategoriaPrenda categoria = p.getTipoPrenda().getCategoria();
            if (categoria == CategoriaPrenda.SUPERIOR) {
                superior = p;
            } else if (categoria == CategoriaPrenda.INFERIOR) {
                inferior = p;
            } else if (categoria == CategoriaPrenda.CALZADO) {
                calzado = p;
            } else if (categoria == CategoriaPrenda.ACCESORIO) {
                accesorios.add(p);
            }
        }

        Outfit outfit = new Outfit(nombre.trim(), new ArrayList<>(), SesionUsuario.getUsuarioActual().getId(), false);
        try {
            if (new GestorOutfits().validarYGuardarOutfit(outfit, superior, inferior, calzado, accesorios)) {
                JOptionPane.showMessageDialog(this, "¡Outfit guardado con éxito!");
                if (alGuardar != null) {
                    alGuardar.run();
                }
            } else {
                JOptionPane.showMessageDialog(this, "No se ha podido guardar el outfit.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
