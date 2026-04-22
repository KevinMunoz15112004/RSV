UDP Reservas - Ejemplo cliente/servidor UDP con JavaFX

Descripción
-----------
Proyecto de ejemplo mínimo que muestra un servidor UDP que crea reservas y un cliente JavaFX que solicita reservas.

Protocolos
---------
- Mensaje de solicitud (cliente -> servidor):
  REQ|<msgId>|BOOK|<name>;<date>;<time>;<people>
- ACK (servidor -> cliente):
  ACK|<msgId>
- Respuesta final (servidor -> cliente):
  RES|<msgId>|OK|<id>;<name>;<date>;<time>;<people>

Archivos principales
-------------------
- src/servidor/UDPServer.java  -> servidor UDP que procesa reservas
- src/servidor/Reservation.java -> modelo de reserva
- src/cliente/UDPClient.java   -> cliente UDP que envía BOOK
- src/cliente/ClientApp.java   -> aplicación JavaFX (UI)

Compilación y ejecución (Windows PowerShell)
-------------------------------------------
Requisitos: JDK 11+ y JavaFX SDK descargado.

# Establece la variable PATH_TO_FX a la carpeta lib de tu JavaFX SDK
$env:PATH_TO_FX = 'C:\ruta\a\javafx-sdk-XX\lib'

# Crear carpeta de clases y compilar
New-Item -ItemType Directory -Force -Path out\classes
$files = Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out\classes $files

# Ejecutar servidor (no necesita JavaFX)
Start-Process powershell -ArgumentList '-NoExit','-Command','java -cp out\classes servidor.UDPServer'

# Ejecutar cliente JavaFX en otra terminal (asegúrate PATH_TO_FX apunta a tu JavaFX SDK)
Start-Process powershell -ArgumentList '-NoExit','-Command',"java --module-path $env:PATH_TO_FX --add-modules javafx.controls,javafx.fxml -cp out\classes cliente.ClientApp"

Notas
-----
- El servidor guarda reservas en memoria (no persistente).
- El cliente realiza mínima validación, la lógica y asignación de ID la realiza el servidor.

