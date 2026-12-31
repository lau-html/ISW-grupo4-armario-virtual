package icai.dtc.isw.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import icai.dtc.isw.GestorPrendas;
import icai.dtc.isw.Prenda;

// Hace lo mismo que GestorPrendas, pero lo que toca la BD se lo manda al servidor (patron Proxy)

public class ClientePrendas extends GestorPrendas {

    private final Client client = new Client();
    private final String emailUsuario;

    public ClientePrendas(String email) {
        super(); // sin email porque este gestor no toca la BD
        this.emailUsuario = email;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Prenda> cargarPrendasUsuario(boolean masRecientes) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("masRecientes", masRecientes);
        HashMap<String, Object> respuesta = enviar("/prendas/cargar", datos);
        if (!ok(respuesta)) {
            return new ArrayList<>();
        }
        return (List<Prenda>) respuesta.get("prendas");
    }

    @Override
    public boolean guardarPrenda(Prenda prenda) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("prenda", prenda);
        return ok(enviar("/prendas/guardar", datos));
    }

    @Override
    public boolean editarPrendaGuardada(List<Prenda> prendas, Prenda cambios) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("prendas", new ArrayList<>(prendas));
        datos.put("cambios", cambios);
        if (!ok(enviar("/prendas/editar", datos))) {
            return false;
        }
        return aplicarCambios(prendas, cambios); // si el servidor cambia, los cambio tambien en local
    }

    @Override
    public boolean eliminarPrendaGuardada(List<Prenda> prendas, int id) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("prendas", new ArrayList<>(prendas));
        datos.put("id", id);
        if (!ok(enviar("/prendas/eliminar", datos))) {
            return false;
        }
        return eliminarPrenda(prendas, id);
    }

    @Override
    public boolean guardarFoto(Prenda prenda) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("prenda", prenda);
        return ok(enviar("/prendas/guardarFoto", datos));
    }

    // añade el email a los datos y manda el mensaje
    private HashMap<String, Object> enviar(String context, HashMap<String, Object> datos) {
        datos.put("email", emailUsuario);
        return client.sentMessage(context, datos);
    }

    private boolean ok(HashMap<String, Object> respuesta) {
        return Boolean.TRUE.equals(respuesta.get("ok")); // false si error o mensaje desconocido
    }
}