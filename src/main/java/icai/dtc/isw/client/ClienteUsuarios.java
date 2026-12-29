package icai.dtc.isw.client;

import java.util.HashMap;

import icai.dtc.isw.domain.Usuario;

// La usan las ventanas en vez de GestorUsuarios: manda los mensajes al servidor
public class ClienteUsuarios {

    private final Client client = new Client();

    // devuelve el usuario si el login es correcto; si no, lanza una excepcion con el motivo
    public Usuario login(String email, String password) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("email", email);
        datos.put("password", password);

        HashMap<String, Object> respuesta = client.sentMessage("/usuarios/login", datos);
        if (!Boolean.TRUE.equals(respuesta.get("ok"))) {
            throw new IllegalArgumentException((String) respuesta.get("error"));
        }
        return (Usuario) respuesta.get("usuario");
    }

    // devuelve true si se ha registrado; si no, lanza una excepcion con el motivo
    public boolean registrar(String email, String password) {
        HashMap<String, Object> datos = new HashMap<>();
        datos.put("email", email);
        datos.put("password", password);

        HashMap<String, Object> respuesta = client.sentMessage("/usuarios/registro", datos);
        if (!Boolean.TRUE.equals(respuesta.get("ok"))) {
            throw new IllegalArgumentException((String) respuesta.get("error"));
        }
        return true;
    }
}
