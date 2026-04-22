package servidor;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servidor UDP simple que procesa solicitudes de reserva.
 * Protocolo textual (campos separados por '|'):
 * REQ|msgId|BOOK|name;date;time;people  -> cliente -> servidor
 * ACK|msgId                             -> servidor -> cliente (inmediato)
 * RES|msgId|OK|id;name;date;time;people  -> servidor -> cliente (respuesta final)
 */
public class UDPServer {

    private static final int SERVER_PORT = 50000;
    private static final int BUFFER_SIZE = 1024;

    private final AtomicInteger idCounter = new AtomicInteger(1);
    private final List<Reservation> reservations = new ArrayList<>();
    private final ExecutorService workers = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        new UDPServer().start();
    }

    private void start() {
        System.out.println("Servidor UDP de reservas iniciando en puerto " + SERVER_PORT);
        try (DatagramSocket socket = new DatagramSocket(SERVER_PORT)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet); // bloqueante
                // Copiar datos para evitar sobreescritura en el buffer compartido
                byte[] data = new byte[packet.getLength()];
                System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
                workers.submit(() -> handlePacket(socket, data, packet.getAddress(), packet.getPort()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            workers.shutdownNow();
        }
    }

    private void handlePacket(DatagramSocket socket, byte[] data, InetAddress clientAddr, int clientPort) {
        String msg = new String(data, StandardCharsets.UTF_8).trim();
        System.out.println("Recibido de " + clientAddr + ":" + clientPort + " -> " + msg);
        try {
            String[] parts = msg.split("\\|", 4);
            if (parts.length < 3) {
                // Ignorar mensajes malformados
                System.out.println("Mensaje mal formado: " + msg);
                return;
            }
            String type = parts[0];
            String msgId = parts[1];

            // Enviar ACK inmediato
            String ack = "ACK|" + msgId;
            sendString(socket, ack, clientAddr, clientPort);

            if ("REQ".equalsIgnoreCase(type) && parts.length >= 4) {
                String command = parts[2];
                String payload = parts[3];
                if ("BOOK".equalsIgnoreCase(command)) {
                    // payload: name;date;time;people
                    String[] p = payload.split(";", 4);
                    if (p.length < 4) {
                        String resErr = String.format("RES|%s|ERROR|Datos de reserva incompletos", msgId);
                        sendString(socket, resErr, clientAddr, clientPort);
                        return;
                    }
                    String name = p[0];
                    String date = p[1];
                    String time = p[2];
                    int people = 1;
                    try { people = Integer.parseInt(p[3]); } catch (NumberFormatException ex) { }

                    // Crear reserva (servidor hace la validación y asigna id)
                    int id = idCounter.getAndIncrement();
                    Reservation r = new Reservation(id, name, date, time, people);
                    synchronized (reservations) {
                        reservations.add(r);
                    }
                    System.out.println("Reserva creada: " + r);

                    String resPayload = String.format("%d;%s;%s;%s;%d", r.getId(), r.getName(), r.getDate(), r.getTime(), r.getPeople());
                    String res = String.format("RES|%s|OK|%s", msgId, resPayload);
                    sendString(socket, res, clientAddr, clientPort);
                } else {
                    String res = String.format("RES|%s|ERROR|Comando desconocido", msgId);
                    sendString(socket, res, clientAddr, clientPort);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendString(DatagramSocket socket, String s, InetAddress addr, int port) {
        try {
            byte[] out = s.getBytes(StandardCharsets.UTF_8);
            DatagramPacket packet = new DatagramPacket(out, out.length, addr, port);
            socket.send(packet);
            System.out.println("Enviado a " + addr + ":" + port + " -> " + s);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

