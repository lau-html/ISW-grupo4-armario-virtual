package icai.dtc.isw.server;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

import icai.dtc.isw.Prenda;
import icai.dtc.isw.message.Message;

// casos en que ServidorPrendas no llega a la base de datos
class ServidorPrendasTest {

    private final ServidorPrendas servidor = new ServidorPrendas();

    @Test
    void sinEmailDevuelveError() {
        Message respuesta = servidor.atender(mensaje("/prendas/cargar", null));

        assertEquals(false, respuesta.getSession().get("ok"));
        assertNotNull(respuesta.getSession().get("error"));
    }

    @Test
    void mensajeDesconocidoDevuelveError() {
        Message respuesta = servidor.atender(mensaje("/prendas/otraCosa", "a@test.com"));

        assertEquals("/prendas/otraCosaResponse", respuesta.getContext());
        assertEquals(false, respuesta.getSession().get("ok"));
    }

    @Test
    void editarPrendaQueNoEstaEnLaListaDevuelveFalse() {
        Message mensaje = mensaje("/prendas/editar", "a@test.com");
        mensaje.getSession().put("prendas", new ArrayList<Prenda>());
        mensaje.getSession().put("cambios", new Prenda(99, "Falda", "Falda", "Negro"));

        assertEquals(false, servidor.atender(mensaje).getSession().get("ok"));
    }

    private Message mensaje(String context, String email) {
        Message mensaje = new Message();
        mensaje.setContext(context);
        mensaje.getSession().put("email", email);
        return mensaje;
    }
}