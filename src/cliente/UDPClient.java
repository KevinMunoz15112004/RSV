package cliente;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Cliente UDP sencillo que envía una solicitud BOOK y espera ACK y RES.
 */
public class UDPClient {
    private final String serverHost;
    private final int serverPort;

    public UDPClient(String serverHost, int serverPort) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
    }

    /**
     * Envía una solicitud de reserva y espera la respuesta final del servidor.
     * No hace validaciones importantes del lado del cliente por requerimiento.
     * @return respuesta textual completa recibida (RES|...)
     */
    public String sendBooking(String name, String date, String time, int people) throws Exception {
        String msgId = UUID.randomUUID().toString().replaceAll("-", "");

        String payload = String.format("%s;%s;%s;%d", name, date, time, people);
        String req = String.format("REQ|%s|BOOK|%s", msgId, payload);

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000); // espera ACK
            InetAddress serverAddr = InetAddress.getByName(serverHost);

            byte[] out = req.getBytes(StandardCharsets.UTF_8);
            DatagramPacket p = new DatagramPacket(out, out.length, serverAddr, serverPort);
            socket.send(p);

            // Esperar ACK
            byte[] buf = new byte[1024];
            DatagramPacket recv = new DatagramPacket(buf, buf.length);
            try {
                socket.receive(recv);
                String rcv = new String(recv.getData(), recv.getOffset(), recv.getLength(), StandardCharsets.UTF_8).trim();
                // Se recibe ACK|msgId u otra cosa
                if (!rcv.startsWith("ACK|" + msgId)) {
                    // Puede ser RES directo o mensaje inesperado, seguir esperando RES
                    System.out.println("Se recibió antes de ACK: " + rcv);
                }
            } catch (java.net.SocketTimeoutException e) {
                // No vino ACK: intentaremos de todos modos esperar RES (servidor podría tardar)
                System.out.println("Timeout esperando ACK, seguir esperando RES...");
            }

            // Ahora esperar RES final (con timeout mayor)
            socket.setSoTimeout(4000);
            try {
                DatagramPacket resp = new DatagramPacket(buf, buf.length);
                socket.receive(resp);
                String res = new String(resp.getData(), resp.getOffset(), resp.getLength(), StandardCharsets.UTF_8).trim();
                return res;
            } catch (java.net.SocketTimeoutException e) {
                throw new Exception("Timeout esperando respuesta final del servidor");
            }
        }
    }
}

