package icai.dtc.isw.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import icai.dtc.isw.GestorOutfits;
import icai.dtc.isw.Outfit;
import icai.dtc.isw.Prenda;
import icai.dtc.isw.message.Message;

// Atiende los mensajes de outfits (/outfits/...) que le pasa el SocketServer
public class ServidorOutfits {

    private final GestorOutfits gestor = new GestorOutfits();

    @SuppressWarnings("unchecked")
    public Message atender(Message mensajeIn) {
        HashMap<String, Object> session = mensajeIn.getSession();
        HashMap<String, Object> respuesta = new HashMap<>();

        try {
            switch (mensajeIn.getContext()) {
                case "/outfits/cargar":
                    int usuarioId = (int) session.get("usuarioId");
                    List<Prenda> prendas = (List<Prenda>) session.get("prendas");
                    respuesta.put("outfits", new ArrayList<>(gestor.cargarOutfitsUsuario(usuarioId, prendas)));
                    respuesta.put("ok", true);
                    break;

                case "/outfits/guardar":
                    Outfit outfit = (Outfit) session.get("outfit");
                    boolean guardado = gestor.validarYGuardarOutfit(outfit,
                            (Prenda) session.get("superior"),
                            (Prenda) session.get("inferior"),
                            (Prenda) session.get("calzado"),
                            (List<Prenda>) session.get("accesorios"));
                    respuesta.put("ok", guardado); // false sin "error" = outfit vacio
                    break;

                case "/outfits/eliminar":
                    respuesta.put("ok", gestor.eliminarOutfit((int) session.get("outfitId")));
                    break;

                case "/outfits/anadirAccesorio":
                    respuesta.put("ok", gestor.anadirAccesorioAOutfit(
                            (String) session.get("nombreOutfit"), (int) session.get("idPrenda")));
                    break;

                case "/outfits/cambiarFavorito":
                    respuesta.put("ok", gestor.cambiarFavorito((Outfit) session.get("outfit")));
                    break;

                default:
                    respuesta.put("ok", false);
                    respuesta.put("error", "Mensaje desconocido: " + mensajeIn.getContext());
            }
        } catch (IllegalArgumentException e) {
            // error de validacion del gestor (ej. falda como accesorio): mando el motivo
            respuesta.put("ok", false);
            respuesta.put("error", e.getMessage());
        }

        Message mensajeOut = new Message();
        mensajeOut.setContext(mensajeIn.getContext() + "Response");
        mensajeOut.setSession(respuesta);
        return mensajeOut;
    }
}
