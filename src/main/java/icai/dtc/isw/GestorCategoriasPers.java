package icai.dtc.isw;

import java.util.ArrayList;
import java.util.List;
import icai.dtc.isw.dao.CategoriaDAO;

public class GestorCategoriasPers {
    private List<String> categorias;
    private final String CATEGORIA_POR_DEFECTO = "FAVORITOS";
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final String email;

    public GestorCategoriasPers() {
        this(null); // sin usuario: no toca la BD (lo usan los tests)
    }

    public GestorCategoriasPers(String email) {
        this.email = email;
        categorias = new ArrayList<>();
        categorias.add(CATEGORIA_POR_DEFECTO);
        cargarDesdeBD();
    }

    //Añade a la lista las categorias que el usuario tiene guardadas en la BD
    public void cargarDesdeBD() {
        if (email == null) {
            return; // sin usuario solo se trabaja en memoria
        }
        for (String nombre : categoriaDAO.getCategoriasUsuario(email)) {
            if (buscarCategoria(nombre) == null) {
                categorias.add(nombre);
            }
        }
    }

    // LAURA: saco los JOptionPane del gestor; los avisos los muevo a la ui
    // devuelve true si la categoria se ha añadido y false si estaba vacia o repetida (lo cambio a public boolean);
    public boolean anadirCategoria(String nuevaCategoria) {
        if (nuevaCategoria == null || nuevaCategoria.trim().isEmpty()) {
            return false; // antes aqui lanzaba joptionpane, si no hay un nombre valido, no creo la categoria

        }
        
        String categoriaLimpia = nuevaCategoria.trim();

        // 2. Validar duplicados ignorando mayúsculas/minúsculas
        for (String cat : categorias) {
            if (cat.trim().equalsIgnoreCase(categoriaLimpia)) {
                return false; // antes aqui lanzaba joptionpane
            }
        }
        categorias.add(categoriaLimpia);
        if (email != null) {
            categoriaDAO.guardarCategoria(categoriaLimpia, email);
        }
        return true;
    }

    // LAURA: lo mismo, devuelve true si la categoria se ha borrado; false si era FAVORITOS o no estaba
    public boolean borrarCategoria(String categoriaABorrar) {
        // Bloquea que "FAVORITOS" se pueda borrar
        if (categoriaABorrar != null && categoriaABorrar.trim().equalsIgnoreCase(CATEGORIA_POR_DEFECTO)) {
            return false; // antes aqui lanzaba joptionpane
        }
        boolean borrada = categorias.remove(categoriaABorrar); // devuelve true si se ha borrado, false si no estaba
        // la borro tambien de la BD
        if (borrada && email != null) {
            categoriaDAO.borrarCategoria(categoriaABorrar, email);
        }
        return borrada;
    }

    public List<String> getCategorias() {
        return categorias;
    }

    // asigno una categoria a una prenda, a su lista de categorias personalizadas; crea la lista si la prenda aun no tenia
    public void asignarCategoria(Prenda prenda, String nombre) {
        if (prenda.getCategoriasPersonalizadas() == null) {
            prenda.setCategoriasPersonalizadas(new ArrayList<>());
        }
        if (!prenda.getCategoriasPersonalizadas().contains(nombre)) {
            prenda.getCategoriasPersonalizadas().add(nombre);
        }
    }

    // quita una categoria de una prenda; si no la tenia (o no tenia lista directamente) no hace nada
    public void quitarCategoria(Prenda prenda, String nombre) {
        if (prenda.getCategoriasPersonalizadas() != null) {
            prenda.getCategoriasPersonalizadas().remove(nombre);
        }
    }

    // marcar o desmarcar favorito: sincronizo la categoria de FAVORITOS en la lista de categoriasPersonalizadas 
    public void marcarFavorito(Prenda prenda, boolean favorito) {
        prenda.setEsFavorito(favorito);
        if (favorito) {
            asignarCategoria(prenda, CATEGORIA_POR_DEFECTO);
        } else {
            quitarCategoria(prenda, CATEGORIA_POR_DEFECTO);
        }
    }

    // guarda en la BD las categorias y el favorito de una prenda (solo si hay usuario)
    public boolean guardarPrenda(Prenda prenda) {
        if (email == null) {
            return false; // sin usuario solo se trabaja en memoria
        }
        return new GestorPrendas().guardarCategoriasYFavorito(prenda, email);
    }

    // borra la categoria y se la quita a todas las prendas que la tenian (y lo guarda en la BD).
    // Devuelve el numero de prendas a las que se les ha quitado, o -1 si no se ha podido borrar
    public int borrarCategoria(String categoriaABorrar, List<Prenda> prendas) {
        String encontrada = buscarCategoria(categoriaABorrar);
        if (encontrada == null || !borrarCategoria(encontrada)) {
            return -1; // no existe o es FAVORITOS
        }
        int prendasCambiadas = 0;
        GestorPrendas gestorPrendas = new GestorPrendas();
        if (prendas != null) {
            for (Prenda prenda : prendas) {
                if (prenda.getCategoriasPersonalizadas() != null
                        && prenda.getCategoriasPersonalizadas().contains(encontrada)) {
                    quitarCategoria(prenda, encontrada);
                    prendasCambiadas++;
                    if (email != null) {
                        gestorPrendas.guardarCategoriasYFavorito(prenda, email);
                    }
                }
            }
        }
        return prendasCambiadas;
    }

    // devuelve las categorias que se pueden borrar (todas menos FAVORITOS)
    public List<String> getCategoriasBorrables() {
        List<String> borrables = new ArrayList<>();
        for (String cat : categorias) {
            if (!cat.equalsIgnoreCase(CATEGORIA_POR_DEFECTO)) {
                borrables.add(cat);
            }
        }
        return borrables;
    }

    // busca una categoria sin distinguir mayusculas y devuelve el nombre tal y como esta guardado (o null si no esta)
    private String buscarCategoria(String nombre) {
        if (nombre == null) {
            return null;
        }
        for (String cat : categorias) {
            if (cat.trim().equalsIgnoreCase(nombre.trim())) {
                return cat;
            }
        }
        return null;
    }
}