package icai.dtc.isw.server;

import java.util.HashMap;

import icai.dtc.isw.controler.GestorUsuarios;
import icai.dtc.isw.domain.Usuario;
import icai.dtc.isw.message.Message;

// Atiende los mensajes de usuarios (/usuarios/...) que le pasa el SocketServer
public class ServidorUsuarios {

    private final GestorUsuarios gestorUsuarios = new GestorUsuarios();

    public Message atender(Message mensajeIn) {
        HashMap<String, Object> session = mensajeIn.getSession();
        HashMap<String, Object> respuesta = new HashMap<>();

        String email = (String) session.get("email");
        String password = (String) session.get("password");

        try {
            switch (mensajeIn.getContext()) {
                case "/usuarios/login":
                    Usuario usuario = gestorUsuarios.login(email, password);
                    respuesta.put("usuario", usuario);
                    respuesta.put("ok", true);
                    break;

                case "/usuarios/registro":
                    boolean registrado = gestorUsuarios.registrar(email, password);
                    respuesta.put("ok", registrado);
                    break;

                default:
                    respuesta.put("ok", false);
                    respuesta.put("error", "Mensaje desconocido: " + mensajeIn.getContext());
            }
        } catch (IllegalArgumentException e) {
            // credenciales erroneas o correo ya registrado: el gestor ya trae el mensaje
            respuesta.put("ok", false);
            respuesta.put("error", e.getMessage());
        } catch (Exception e) {
            respuesta.put("ok", false);
            respuesta.put("error", "Error de conexión con la base de datos: " + e.getMessage());
        }

        Message mensajeOut = new Message();
        mensajeOut.setContext(mensajeIn.getContext() + "Response");
        mensajeOut.setSession(respuesta);
        return mensajeOut;
    }
}