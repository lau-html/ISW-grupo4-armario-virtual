package icai.dtc.isw.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import icai.dtc.isw.GestorPrendas;
import icai.dtc.isw.Prenda;
import icai.dtc.isw.message.Message;

// Atiende los mensajes de prendas (/prendas/...) que le pasa el SocketServer
public class ServidorPrendas {

    @SuppressWarnings("unchecked")
    public Message atender(Message mensajeIn) {
        HashMap<String, Object> session = mensajeIn.getSession();
        HashMap<String, Object> respuesta = new HashMap<>();

        String email = (String) session.get("email");
        if (email == null) {
            respuesta.put("ok", false);
            respuesta.put("error", "No hay usuario: inicia sesión de nuevo.");
        } else {
            GestorPrendas gestor = new GestorPrendas(email);

            switch (mensajeIn.getContext()) {
                case "/prendas/cargar":
                    boolean masRecientes = (boolean) session.get("masRecientes");
                    respuesta.put("prendas", new ArrayList<>(gestor.cargarPrendasUsuario(masRecientes)));
                    respuesta.put("ok", true);
                    break;

                case "/prendas/guardar":
                    respuesta.put("ok", gestor.guardarPrenda((Prenda) session.get("prenda")));
                    break;

                case "/prendas/editar":
                    respuesta.put("ok", gestor.editarPrendaGuardada(
                            (List<Prenda>) session.get("prendas"), (Prenda) session.get("cambios")));
                    break;

                case "/prendas/eliminar":
                    respuesta.put("ok", gestor.eliminarPrendaGuardada(
                            (List<Prenda>) session.get("prendas"), (int) session.get("id")));
                    break;

                case "/prendas/guardarFoto":
                    respuesta.put("ok", gestor.guardarFoto((Prenda) session.get("prenda")));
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