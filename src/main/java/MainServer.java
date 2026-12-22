import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static java.lang.IO.println;

void main() {
    ExecutorService pool = Executors.newCachedThreadPool();

    try (ServerSocket serverSocket = new ServerSocket(5000)) {
        println("Server avviato sulla porta 5000...");

        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                println("Nuovo client connesso: " + clientSocket.getInetAddress());
                pool.execute(() -> gestisciClient(clientSocket));
            } catch (IOException e) {
                println("Impossibile accettare client: " + e.getMessage());
            }
        }
    } catch (IOException e) {
        println("Errore durante l'apertura del Socket (livello server): " + e.getMessage());
    }
}

void gestisciClient(Socket socket) {
    try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
    ) {
        out.println("BENVENUTO");
        String messaggio;
        while ((messaggio = in.readLine()) != null) {
            println("Ricevuto: " + messaggio);
            println("ACK|" + messaggio);
        }
    } catch (IOException e) {
        println("Client disconnesso: " + e.getMessage());
    }
}