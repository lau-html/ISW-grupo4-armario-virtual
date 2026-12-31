package icai.dtc.isw.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import icai.dtc.isw.GestorCategoriasPers;
import icai.dtc.isw.Prenda;
import icai.dtc.isw.message.Message;

// Atiende los mensajes de categorias (/categorias/...) que le pasa el SocketServer
public class ServidorCategorias {

    @SuppressWarnings("unchecked")
    public Message atender(Message mensajeIn) {
        HashMap<String, Object> session = mensajeIn.getSession();
        HashMap<String, Object> respuesta = new HashMap<>();

        String email = (String) session.get("email");
        if (email == null) {
            respuesta.put("ok", false);
            respuesta.put("error", "No hay usuario: inicia sesión de nuevo.");
        } else {
            // el gestor con email carga las categorias del usuario y guarda en la BD
            GestorCategoriasPers gestor = new GestorCategoriasPers(email);

            switch (mensajeIn.getContext()) {
                case "/categorias/cargar":
                    respuesta.put("categorias", new ArrayList<>(gestor.getCategorias()));
                    respuesta.put("ok", true);
                    break;

                case "/categorias/anadir":
                    String nueva = (String) session.get("nombre");
                    respuesta.put("ok", gestor.anadirCategoria(nueva));
                    break;

                case "/categorias/borrar":
                    String aBorrar = (String) session.get("nombre");
                    List<Prenda> prendas = (List<Prenda>) session.get("prendas");
                    int cambiadas = gestor.borrarCategoria(aBorrar, prendas);
                    respuesta.put("ok", cambiadas >= 0);
                    respuesta.put("prendasCambiadas", cambiadas);
                    break;

                case "/categorias/guardarPrenda":
                    Prenda prenda = (Prenda) session.get("prenda");
                    respuesta.put("ok", gestor.guardarPrenda(prenda));
                    break;

                default:
                    respuesta.put("ok", false);
                    respuesta.put("error", "Mensaje desconocido: " + mensajeIn.getContext());
            }
        }

        Message mensajeOut = new Message();
        mensajeOut.setContext(mensajeIn.getContext() + "Response");
        mensajeOut.setSession(respuesta);
        return mensajeOut;
    }
}
