package cliente;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador para la vista FXML del cliente.
 */
public class ClientController {

    @FXML private TextField tfName;
    @FXML private TextField tfDate;
    @FXML private TextField tfTime;
    @FXML private TextField tfPeople;
    @FXML private Button btnReserve;
    @FXML private TextArea taLog;

    private final String SERVER_HOST = "localhost";
    private final int SERVER_PORT = 50000;

    @FXML
    private void handleReserve(ActionEvent event) {
        String name = tfName.getText();
        String date = tfDate.getText();
        String time = tfTime.getText();
        int people = 1;
        try {
            people = Integer.parseInt(tfPeople.getText());
        } catch (NumberFormatException ex) {
            // dejamos el valor por defecto
        }

        final int peopleFinal = people;

        taLog.appendText("Enviando reserva...\n");

        new Thread(() -> {
            UDPClient client = new UDPClient(SERVER_HOST, SERVER_PORT);
            try {
                String res = client.sendBooking(name, date, time, peopleFinal);

                // Parsear la respuesta y mostrar un texto más amigable
                String display;
                if (res != null && res.startsWith("RES|")) {
                    String[] rparts = res.split("\\|", 4);
                    if (rparts.length >= 4) {
                        String status = rparts[2];
                        String payload = rparts[3];
                        if ("OK".equalsIgnoreCase(status)) {
                            // payload esperado: id;name;date;time;people
                            String[] f = payload.split(";", 5);
                            if (f.length >= 5) {
                                String id = f[0];
                                String rName = f[1];
                                String rDate = f[2];
                                String rTime = f[3];
                                String rPeople = f[4];
                                display = String.format("Reserva confirmada: %s — %s (%s personas)", rName, rTime + " el " + rDate, rPeople);
                            } else {
                                display = "Reserva confirmada (datos incompletos): " + payload;
                            }
                        } else {
                            display = "Error del servidor: " + payload;
                        }
                    } else {
                        display = "Respuesta mal formada: " + res;
                    }
                } else {
                    display = "Respuesta inesperada: " + res;
                }

                final String toShow = display;
                Platform.runLater(() -> taLog.appendText(toShow + "\n"));
            } catch (Exception e) {
                Platform.runLater(() -> taLog.appendText("Error: " + e.getMessage() + "\n"));
            }
        }, "udp-client-thread").start();
    }
}

