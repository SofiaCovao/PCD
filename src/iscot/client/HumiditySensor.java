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
import iscot.events.SensorEvent.HumiditySensorEvent;

public class HumiditySensor implements Runnable {
	private Areas area;
	private Socket socket;
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private String deviceId;

	public HumiditySensor(Areas area) {
		this.area = area;
	}
	
	public static void main(String[] args) throws NumberFormatException, InterruptedException, IOException {
		if(args.length!=3) {
			System.err.println("Invalid arguments!");
			return;
		}
		try {

			//register with the server
			Areas area=Areas.valueOf(args[2]);
			HumiditySensor sensor = new HumiditySensor(area);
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
			JFrame janela = new JFrame("Humidade em "+area);
			janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

			
			// Criar os componentes gráficos
			JPanel painel=new JPanel();
			painel.setLayout(new BorderLayout());
			SensorControl sensorControl= new SensorControl( "☀", "Humidade - "+area, "%",
				    0, 100, 1, 50,
				    valor -> {
				    	HumiditySensorEvent evento = new HumiditySensorEvent(area, Type.SENSOR, valor);
				    	
				    	sendEvent(evento);
				    	
				    	System.out.println("Área: " + evento.getArea());
				    	System.out.println("Tipo: " + evento.getType());
				    	System.out.println("Humidade: " + evento.getHumidity());
				    	
				    });
			
			painel.add(sensorControl,BorderLayout.CENTER);
			janela.setContentPane(painel);
			janela.setLocation(600, 400);
			janela.setMinimumSize(janela.getSize());
			janela.pack();
			janela.setVisible(true);
			
		}
	
	private  synchronized void sendEvent(HumiditySensorEvent evento) {
		try {
			out.writeObject(evento);
			out.flush();
		} catch (IOException e) {
			System.err.println("Erro ao enviar evento: " + e.getMessage());
		}
	}

	@Override
	public void run() {
		try {
			while (!socket.isClosed()) {
				Object evento = in.readObject();

				System.out.println("Mensagem recebida do servidor: " + evento);

				// Temos ainda que tratar os eventos recebidos do servidor
			}

		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Ligação ao servidor terminada.");
		}
	}

} 
