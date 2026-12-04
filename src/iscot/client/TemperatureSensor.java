package iscot.client;

import java.awt.BorderLayout;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent.RegistrationEvent;
import iscot.events.SensorEvent.TemperatureSensorEvent;

public class TemperatureSensor implements Runnable {
	private Socket socket; // ligação TCP ao servidor
	private Areas area;
	private ObjectInputStream in; // recebe objetos enviados pelo servidor
	private ObjectOutputStream out; // permite enviar objetos ao servidor 
	private String deviceId;

	public TemperatureSensor(Areas area) {
		this.area = area;

	}

	public static void main(String[] args) throws InterruptedException {

		if (args.length != 3) {
			System.err.println("Invalid arguments!");
			return;
		}
		try {

			Areas area = Areas.valueOf(args[2]); // converte essa String num valor do enum Areas
			TemperatureSensor sensor = new TemperatureSensor(area);

			sensor.connectToServer(args[0], Integer.parseInt(args[1]));

			Thread thread = new Thread(sensor);
			thread.start();

			sensor.createGUI();

		} catch (Exception e) {
			System.err.println("Erro ao iniciar o sensor: " + e.getMessage());
		}
	}

	private void connectToServer(String ip, int port) throws IOException {
		socket = new Socket(ip, port);
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());

		 RegistrationEvent evento = new RegistrationEvent(area, Type.SENSOR);

		out.writeObject(evento);
	    out.flush();

	}

	private void createGUI() {

		JFrame janela = new JFrame("Temperatura em " + area);
		janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel painel = new JPanel();
		painel.setLayout(new BorderLayout());

		SensorControl sensorControl = new SensorControl("🌡", "Temperatura - " + area, "°C", -10, 50, 1, 22, 
				valor -> {

			TemperatureSensorEvent evento = new TemperatureSensorEvent(area, Type.SENSOR, valor);
			
			sendEvent(evento); // Envia o evento para o servidor

			System.out.println("Área: " + evento.getArea());
			System.out.println("Tipo: " + evento.getType());
			System.out.println("Temperatura: " + evento.getTemperature() + " °C");
		});

		painel.add(sensorControl, BorderLayout.CENTER);

		janela.setContentPane(painel);
		janela.setLocation(600, 400);
		janela.pack();
		janela.setVisible(true);
	}
	
	private synchronized void sendEvent(TemperatureSensorEvent evento) { // evento que criamos no lambda do slider; O synchronized impede que duas threads utilizem este método simultaneamente
		try {
			out.writeObject(evento); //Serializa o objeto
			out.flush();
		} catch (IOException e) {
			System.err.println("Erro ao enviar evento: " + e.getMessage());
		}
	}

	@Override
	public void run() {
		try {
			while (!socket.isClosed()) {
				Object evento = in.readObject(); // Lê o objeto enviado pelo servidor
				System.out.println("Mensagem recebida do servidor: " + evento);

				// Temos ainda que tratar os eventos recebidos do servidor
			}
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Ligação ao servidor terminada.");
		}
	}
}
