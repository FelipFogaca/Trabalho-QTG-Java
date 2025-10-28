package trabalhoQuaseTudoGostoso;

import java.util.ArrayList;

// Importações para o servidor HTTP
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Preparo implements HttpHandler {
    private int id;
    private String preparo;
    private String tempoPreparo;

    private static ArrayList<Preparo> preparos = new ArrayList<>();
    private static int contador = 1;

    public Preparo() {

    }

    public Preparo(String preparo, String tempoPreparo) {
        this.id = contador++;
        this.preparo = preparo;
        this.tempoPreparo = tempoPreparo;

        preparos.add(this);
    }

    public void setPreparo(String preparo) {
        this.preparo = preparo;
    }

    public void setTempoPreparo(String tempoPreparo) {
        this.tempoPreparo = tempoPreparo;
    }

    public int getId() {
        return this.id;
    }

    public String getPreparo() {
        return this.preparo;
    }

    public String getTempoPreparo() {
        return this.tempoPreparo;
    }

    public static ArrayList<Preparo> getPreparos() {
        return preparos;
    }

    @Override
    public String toString() {
        return "ID: " + this.getId() + " - Preparo: " + this.getPreparo() + " - Tempo de Preparo: " + this.getTempoPreparo();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (method.equalsIgnoreCase("GET")) {
            handleGet(exchange);
        } else if (method.equalsIgnoreCase("POST")) {
            handlePost(exchange);
        } else {
            String response = "Método não suportado";
            byte[] bytes = response.getBytes("UTF-8");
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(405, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < preparos.size(); i++) {
            Preparo p = preparos.get(i);
            json.append(String.format("{\"id\": \"%s\",\"Preparo\": \"%s\",\"Tempo de Preparo\": \"%s\"}",
                    p.getId(), p.getPreparo(), p.getTempoPreparo()));
            if (i < preparos.size() - 1) json.append(",");
        }
        json.append("]");

        byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        // Parse simples (sem Gson)
        // Exemplo de entrada: {"nome":"Italiana", "ativo":"true"}
        String preparo = body.replaceAll(".*\"Preparo\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String tempoPreparo = body.replaceAll(".*\"Tempo de Preparo\"\\s*:\\s*\"([^\"]+)\".*", "$1");
    
        new Preparo(preparo, tempoPreparo);

        String response = "{\"message\": \"Preparo adicionado com sucesso\"}";
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(201, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
