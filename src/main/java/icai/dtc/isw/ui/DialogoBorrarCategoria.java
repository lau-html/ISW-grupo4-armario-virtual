package icai.dtc.isw.ui;

import java.awt.Component;
import java.util.List;

import javax.swing.JOptionPane;

import icai.dtc.isw.GestorCategoriasPers;
import icai.dtc.isw.Prenda;

// dialogo para borrar una categoria personalizada desde la interfaz.
// Pregunta que categoria borrar, pide confirmacion y se la quita tambien a las prendas que la tenian
public class DialogoBorrarCategoria {

    // devuelve true si se ha borrado alguna categoria (para que la ventana se actualice)
    public static boolean mostrar(Component padre, GestorCategoriasPers gestor, List<Prenda> prendas) {
        List<String> borrables = gestor.getCategoriasBorrables();
        if (borrables.isEmpty()) {
            Tema.getInstancia().mostrarAviso(padre, "No tienes categorías personalizadas para borrar.\nLa categoría FAVORITOS no se puede borrar.", "Borrar categoría", JOptionPane.INFORMATION_MESSAGE); 
            return false;
        }

        // desplegable con las categorias que se pueden borrar
        String elegida = Tema.getInstancia().elegirOpcion(padre, "¿Qué categoría quieres borrar?", "Borrar categoría", borrables.toArray());
        if (elegida == null) {
            return false; // ha cancelado
        }

        int numPrendas = contarPrendasCon(elegida, prendas);
        String aviso = "¿Seguro que quieres borrar la categoría '" + elegida + "'?";
        if (numPrendas > 0) {
            aviso += "\nSe quitará de " + numPrendas + (numPrendas == 1 ? " prenda." : " prendas.");
        }
        if (!Tema.getInstancia().confirmar(padre, aviso, "Confirmar borrado")) { // si no pulsa Si, no se borra (no por defecto)
            return false;
        }

        if (gestor.borrarCategoria(elegida, prendas) < 0) {
            Tema.getInstancia().mostrarAviso(padre, "No se ha podido borrar la categoría.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        Tema.getInstancia().mostrarAviso(padre, "Categoría '" + elegida + "' borrada.", "Borrar categoría", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    private static int contarPrendasCon(String categoria, List<Prenda> prendas) {
        int total = 0;
        if (prendas == null) {
            return 0;
        }
        for (Prenda p : prendas) {
            if (p.getCategoriasPersonalizadas() != null && p.getCategoriasPersonalizadas().contains(categoria)) {
                total++;
            }
        }
        return total;
    }
}
