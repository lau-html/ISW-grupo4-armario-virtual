package icai.dtc.isw.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import icai.dtc.isw.GestorCategoriasPers;
import icai.dtc.isw.Prenda;

// Hace lo mismo que GestorCategoriasPers en memoria (para la pantalla),
// pero lo que toca la BD se lo manda al servidor (patron Proxy)
public class ClienteCategorias extends GestorCategoriasPers {

    private final Client client = new Client();
    private final String emailUsuario;

    @SuppressWarnings("unchecked")
    public ClienteCategorias(String email) {
        super(); // gestor en memoria, sin BD
        this.emailUsuario = email;

        // pido al servidor las categorias del usuario y las meto en memoria
        HashMap<String, Object> respuesta = enviar("/categorias/cargar", new HashMap<>());
        if (ok(respuesta)) {
            for (String nombre : (List<String>) respuesta.get("categorias")) {
                super.anadirCategoria(nombre); // FAVORITOS ya esta, la ignora sola
            }
        }
    }

    @Override
    public boolean anadirCategoria(String nuevaCategoria) {
        if (!super.anadirCategoria(nuevaCategoria)) {
            return false; // vacia o repetida: ni la mando
        }
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("nombre", nuevaCategoria.trim());
        return ok(enviar("/categorias/anadir", datos));
    }

    @Override
    public int borrarCategoria(String categoriaABorrar, List<Prenda> prendas) {
        // primero al servidor, con las prendas tal y como estan (todavia con la categoria)
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("nombre", categoriaABorrar);
        datos.put("prendas", prendas == null ? new ArrayList<Prenda>() : new ArrayList<>(prendas));
        if (!ok(enviar("/categorias/borrar", datos))) {
            return -1;
        }
        // despues en memoria, para que la pantalla se actualice
        return super.borrarCategoria(categoriaABorrar, prendas);
    }

    @Override
    public boolean guardarPrenda(Prenda prenda) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("prenda", prenda);
        return ok(enviar("/categorias/guardarPrenda", datos));
    }

    // añade el email a los datos y manda el mensaje
    private HashMap<String, Object> enviar(String context, HashMap<String, Object> datos) {
        datos.put("email", emailUsuario);
        return client.sentMessage(context, datos);
    }

    private boolean ok(HashMap<String, Object> respuesta) {
        return Boolean.TRUE.equals(respuesta.get("ok"));
    }
}
