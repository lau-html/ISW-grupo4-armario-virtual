package icai.dtc.isw.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import icai.dtc.isw.GestorOutfits;
import icai.dtc.isw.Outfit;
import icai.dtc.isw.Prenda;

// Hace lo mismo que GestorOutfits, pero lo que toca la BD se lo manda al servidor (patron Proxy)
public class ClienteOutfits extends GestorOutfits {

    private final Client client = new Client();

    @Override
    @SuppressWarnings("unchecked")
    public List<Outfit> cargarOutfitsUsuario(int usuarioId, List<Prenda> todasLasPrendas) {
        List<Prenda> prendas = todasLasPrendas == null ? new ArrayList<>() : todasLasPrendas;

        HashMap<String, Object> datos = new HashMap<>();
        datos.put("usuarioId", usuarioId);
        datos.put("prendas", new ArrayList<>(prendas));
        HashMap<String, Object> respuesta = client.sentMessage("/outfits/cargar", datos);
        if (!ok(respuesta)) {
            return new ArrayList<>();
        }

        List<Outfit> outfits = (List<Outfit>) respuesta.get("outfits");
        // el servidor devuelve copias de las prendas: las cambio por las de la pantalla (mismo id)
        for (Outfit outfit : outfits) {
            List<Prenda> mismas = new ArrayList<>();
            for (Prenda copia : outfit.getPrendas()) {
                for (Prenda p : prendas) {
                    if (p.getId() == copia.getId()) {
                        mismas.add(p);
                        break;
                    }
                }
            }
            outfit.setPrendas(mismas);
        }
        return outfits;
    }

    @Override
    public boolean validarYGuardarOutfit(Outfit outfit, Prenda superior, Prenda inferior, Prenda calzado, List<Prenda> accesorios) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("outfit", outfit);
        datos.put("superior", superior);
        datos.put("inferior", inferior);
        datos.put("calzado", calzado);
        datos.put("accesorios", accesorios == null ? new ArrayList<Prenda>() : new ArrayList<>(accesorios));

        HashMap<String, Object> respuesta = client.sentMessage("/outfits/guardar", datos);
        if (ok(respuesta)) {
            return true;
        }
        if (respuesta.get("error") != null) {
            // error de validacion: lo lanzo igual que el gestor para que la ventana lo enseñe
            throw new IllegalArgumentException((String) respuesta.get("error"));
        }
        return false; // outfit vacio
    }

    @Override
    public boolean eliminarOutfit(int outfitId) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("outfitId", outfitId);
        return ok(client.sentMessage("/outfits/eliminar", datos));
    }

    @Override
    public boolean anadirAccesorioAOutfit(String nombreOutfit, int idPrenda) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("nombreOutfit", nombreOutfit);
        datos.put("idPrenda", idPrenda);
        return ok(client.sentMessage("/outfits/anadirAccesorio", datos));
    }

    @Override
    public boolean cambiarFavorito(Outfit outfit) {
        if (outfit == null || outfit.getId() <= 0) {
            return false;
        }
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("outfit", outfit);
        if (ok(client.sentMessage("/outfits/cambiarFavorito", datos))) {
            outfit.setFavorito(!outfit.isFavorito()); // el servidor lo cambio en su copia: lo cambio tambien aqui
            return true;
        }
        return false;
    }

    private boolean ok(HashMap<String, Object> respuesta) {
        return Boolean.TRUE.equals(respuesta.get("ok"));
    }
}