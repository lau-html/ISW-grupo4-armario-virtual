package icai.dtc.isw.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import icai.dtc.isw.EstiloPrenda;
import icai.dtc.isw.Prenda;
import icai.dtc.isw.Temporada;
import icai.dtc.isw.TipoPrenda;


public class FormularioPrenda extends JFrame {

    private JTextField txtNombre, txtDescripcion, txtColor, txtMarca;
    private JComboBox<TipoPrenda> cbTipo;
    private JComboBox<EstiloPrenda> cbEstilo;
    private JComboBox<Temporada> cbTemporada;
    private JCheckBox chkAccesorio;
    private JButton btnGuardar;
    private JVentana ventanaPrincipal;
    private JButton btnFoto;
    private JLabel lblFoto;
    private String rutaFotoSeleccionada;
    private SelectorCategorias selectorCategorias;

    public FormularioPrenda() {
        this(null);
    }

    public FormularioPrenda(JVentana ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;

        setTitle("dressB - Nueva prenda");
        setSize(500, 540);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        Tema tema = Tema.getInstancia(); // la instancia de tema
        getContentPane().setBackground(Tema.CREMA); // fondo crema detras

        txtNombre = new JTextField();
        txtDescripcion = new JTextField();
        txtColor = new JTextField();
        txtMarca = new JTextField();
        Tema.getInstancia().estilizarCampoTexto(txtNombre); 
        Tema.getInstancia().estilizarCampoTexto(txtDescripcion); 
        Tema.getInstancia().estilizarCampoTexto(txtColor); 
        Tema.getInstancia().estilizarCampoTexto(txtMarca); 

        cbTipo = new JComboBox<>(TipoPrenda.values());
        cbEstilo = new JComboBox<>(EstiloPrenda.values());
        cbTemporada = new JComboBox<>(Temporada.values());
        tema.estilizarDesplegable(cbTipo); // fuente y color de Tema
        tema.estilizarDesplegable(cbEstilo);
        tema.estilizarDesplegable(cbTemporada);
        chkAccesorio = new JCheckBox("Se puede usar como accesorio");
        tema.estilizarCasilla(chkAccesorio);

        JPanel campos = new JPanel(new GridLayout(9, 2, 10, 10));
        campos.setBackground(Tema.CREMA); // fondo campos crema
        campos.add(tema.crearEtiquetaNegrita(" Nombre:"));
        campos.add(txtNombre);
        campos.add(tema.crearEtiquetaNegrita(" Tipo / Categoría:"));
        campos.add(cbTipo);
        campos.add(tema.crearEtiquetaNegrita(" Descripción:"));
        campos.add(txtDescripcion);
        campos.add(tema.crearEtiquetaNegrita(" Estilo:"));
        campos.add(cbEstilo);
        campos.add(tema.crearEtiquetaNegrita(" Color:"));
        campos.add(txtColor);
        campos.add(tema.crearEtiquetaNegrita(" Marca:"));
        campos.add(txtMarca);
        campos.add(tema.crearEtiquetaNegrita(" Temporada:"));
        campos.add(cbTemporada);
        campos.add(tema.crearEtiquetaNegrita(" Accesorio:"));
        campos.add(chkAccesorio);

        btnFoto = tema.crearBoton("Seleccionar foto..."); 
        lblFoto = tema.crearEtiqueta("Sin foto");
        btnFoto.addActionListener(e -> {
            String ruta = SelectorFoto.elegirFoto(this);
            if (ruta != null) {
                rutaFotoSeleccionada = ruta;
                lblFoto.setText(SelectorFoto.nombreArchivo(ruta));
            }
        });
        JPanel panelFoto = new JPanel(new BorderLayout(5, 0));
        panelFoto.setBackground(Tema.CREMA);
        panelFoto.add(btnFoto, BorderLayout.WEST);
        panelFoto.add(lblFoto, BorderLayout.CENTER);
        campos.add(tema.crearEtiquetaNegrita(" Foto:"));
        campos.add(panelFoto);

        List<String> categorias = ventanaPrincipal != null
                ? ventanaPrincipal.getCategoriasPersonalizadas() : new ArrayList<>();
        selectorCategorias = new SelectorCategorias(categorias, null);
        JPanel panelCategorias = new JPanel(new BorderLayout(10, 0));
        panelCategorias.setBackground(Tema.CREMA);
        panelCategorias.add(tema.crearEtiquetaNegrita(" Categorías:"), BorderLayout.WEST);
        panelCategorias.add(selectorCategorias, BorderLayout.CENTER);

        btnGuardar = tema.crearBoton("Guardar Prenda"); 
        btnGuardar.addActionListener(e -> guardarDatos());

        JPanel zonaInferior = new JPanel(new BorderLayout(0, 10));
        zonaInferior.setBackground(Tema.CREMA);
        zonaInferior.add(panelCategorias, BorderLayout.CENTER);
        zonaInferior.add(btnGuardar, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBackground(Tema.CREMA);
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(campos, BorderLayout.CENTER);
        contenido.add(zonaInferior, BorderLayout.SOUTH);
        add(contenido, BorderLayout.CENTER);
    }

    private void guardarDatos() {
        String nombre = txtNombre.getText().trim();
        String tipo = ((TipoPrenda) cbTipo.getSelectedItem()).getEtiqueta();
        String descripcion = txtDescripcion.getText().trim();
        String estilo = ((EstiloPrenda) cbEstilo.getSelectedItem()).getEtiqueta();
        String color = txtColor.getText().trim();
        String marca = txtMarca.getText().trim();
        String temporada = ((Temporada) cbTemporada.getSelectedItem()).getEtiqueta();

        if (nombre.isEmpty() || color.isEmpty()) {
            Tema.getInstancia().mostrarAviso(this, "El nombre y el color son obligatorios", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Prenda nuevaPrenda = new Prenda(nombre, descripcion, tipo, color, estilo, marca, temporada);
        nuevaPrenda.setRutaFoto(rutaFotoSeleccionada);
        nuevaPrenda.setUsableComoAccesorio(chkAccesorio.isSelected());
        nuevaPrenda.setCategoriasPersonalizadas(new ArrayList<>(selectorCategorias.getSeleccionadas()));

        if (ventanaPrincipal != null && !ventanaPrincipal.agregarPrenda(nuevaPrenda)) {
            return; // el aviso de error lo enseña la ventana principal
        }

        Tema.getInstancia().mostrarAviso(this, "¡Prenda añadida al armario!", "Nueva prenda", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FormularioPrenda ventana = new FormularioPrenda();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
