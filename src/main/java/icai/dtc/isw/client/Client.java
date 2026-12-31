package icai.dtc.isw.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;

import icai.dtc.isw.configuration.PropertiesISW;
import icai.dtc.isw.message.Message;

public class Client {
	private String host;
	private int port;

	public Client(String host, int port) {
		this.host = host;
		this.port = port;
	}

	// coge el host y el puerto del servidor de properties.xml
	public Client() {
		this.host = PropertiesISW.getInstance().getProperty("host");
		this.port = Integer.parseInt(PropertiesISW.getInstance().getProperty("port"));
	}

	// manda un mensaje al servidor y devuelve lo que responde
	// si no puede conectar, devuelve "ok" = false y el motivo en "error"
	public HashMap<String, Object> sentMessage(String context, HashMap<String, Object> session) {
		Message mensajeEnvio = new Message();
		Message mensajeVuelta = new Message();
		mensajeEnvio.setContext(context);
		mensajeEnvio.setSession(session);

		boolean conectado = this.sent(mensajeEnvio, mensajeVuelta);
		if (!conectado) {
			HashMap<String, Object> error = new HashMap<>();
			error.put("ok", false);
			error.put("error", "No se ha podido conectar con el servidor.");
			return error;
		}
		return mensajeVuelta.getSession();
	}

	// abre el socket, manda el mensaje y lee la respuesta. Devuelve false si algo falla
	public boolean sent(Message messageOut, Message messageIn) {
		try (Socket socket = new Socket(host, port)) {
			ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
			out.writeObject(messageOut);
			out.flush();

			ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
			Message respuesta = (Message) in.readObject();
			messageIn.setContext(respuesta.getContext());
			messageIn.setSession(respuesta.getSession());
			return true;
		} catch (IOException | ClassNotFoundException e) {
			System.err.println("No se ha podido hablar con el servidor " + host + ":" + port);
			return false;
		}
	}
}