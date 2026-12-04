package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.UUID;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent.RegistrationEvent;

public class ClientHandler extends Thread{ //Atendimento de um cliente por um servidor; Cada um executado numa thread independente
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private Socket socket;
	private String deviceId;
	private Areas area;
	private Type type;
	
	public ClientHandler(Socket socket) {
		this.socket=socket; 
	 }
	
	public void doConnections(Socket socket) throws IOException{ //Prepara os canais de comunicação
		out = new ObjectOutputStream(socket.getOutputStream());
		out.flush();
		in = new ObjectInputStream(socket.getInputStream());
	}
	
	
	public void serve() throws IOException, ClassNotFoundException { //Trata da comunicação com o cliente
		
		registerClient();
		while(true) {
			// Fazer a mágica acontecer --> Trata a comunicação com o cliente (Recebe o evento de registo e é tratado o pedido de ligação do cliente)
			Object evento = in.readObject();
            System.out.println("Evento recebido: " + evento);

            // Temos de Tratar os diferentes tipos de eventos
		}
	}
	
	private void registerClient() throws IOException, ClassNotFoundException {
		
		Object evento = in.readObject();
		
		if (evento instanceof RegistrationEvent) { //Verifica se o objeto recebido pertence á classe ResgistrationEvent
			RegistrationEvent registo = (RegistrationEvent) evento;
			this.area = registo.getArea();
			this.type = registo.getType();
			this.deviceId = UUID.randomUUID().toString();
			
	        System.out.println("Cliente registado!");
	        System.out.println("Área: " + area);
	        System.out.println("Tipo: " + type);

	        out.writeObject(deviceId);
	        out.flush();

	    } else {
	        throw new IOException("O primeiro objeto recebido não é um RegistrationEvent.");
		}
	}
	
	
	@Override
	public void run() {
		try {
			doConnections(socket);
			serve();
		} catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
	}

}
