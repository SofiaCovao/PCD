package iscot.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server { // Aceita ligações e cria uma thread para cada cliente

	public static final int PORTO = 8080;

	public Server() {

	}

	public void startServing() throws IOException {

		ServerSocket ss = new ServerSocket(PORTO);
		
		try {
			while (true) {

				Socket socket = ss.accept(); // Espera que o cliente se ligue

				System.out.println("Cliente ligado!");

				ClientHandler cliente = new ClientHandler(socket);
				cliente.start();

			}

		} finally {
			ss.close();
		}

	}
	
	public static void main(String[] args) {
	    Server servidor = new Server();

	    try {
	        servidor.startServing();
	    } catch (IOException e) {
	        System.err.println("Erro ao iniciar o servidor: " + e.getMessage());
	    }
	}
}
