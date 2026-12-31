package icai.dtc.isw.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class SelectorCategorias extends JScrollPane {

    private final List<JCheckBox> casillas = new ArrayList<>();

    public SelectorCategorias(List<String> disponibles, List<String> marcadas) {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(Tema.CREMA_CLARO);
        if (disponibles == null || disponibles.isEmpty()) {
            JLabel aviso = Tema.getInstancia().crearEtiqueta("Aún no has creado categorías"); // etiqueta con el estilo de Tema y posterior CENTRADO
            aviso.setAlignmentX(Component.CENTER_ALIGNMENT); // centrada en horizontal
            contenido.add(Box.createVerticalGlue()); // hueco arriba para centrar el aviso
            contenido.add(aviso);
            contenido.add(Box.createVerticalGlue()); // hueco abajo para centrar el aviso
        } else {
            for (String nombre : disponibles) {
                JCheckBox casilla = new JCheckBox(nombre);
                Tema.getInstancia().estilizarCasilla(casilla);
                casilla.setSelected(marcadas != null && marcadas.contains(nombre));
                casillas.add(casilla);
                contenido.add(casilla);
            }
        }
        setViewportView(contenido);
        getViewport().setBackground(Tema.CREMA_CLARO); // fondo crema en zona vacia 
        setBorder(BorderFactory.createLineBorder(new Color(235, 225, 218))); // borde fino en vez de gris
        setPreferredSize(new Dimension(260, 80));
    }

    public List<String> getSeleccionadas() {
        List<String> seleccionadas = new ArrayList<>();
        for (JCheckBox casilla : casillas) {
            if (casilla.isSelected()) {
                seleccionadas.add(casilla.getText());
            }
        }
        return seleccionadas;
    }
}
