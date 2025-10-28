package trabalhoQuaseTudoGostoso;

import java.util.ArrayList;

// Importações para o servidor HTTP
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Dificuldade implements HttpHandler {
    private int id;
    private String nomeDificuldade;
    

    private static ArrayList<Dificuldade> dificuldades = new ArrayList<>();
    private static int contador = 1;

    public Dificuldade() {

    }

    public Dificuldade(String nomeDificuldade) {
        this.id = contador++;
        this.nomeDificuldade = nomeDificuldade;

        dificuldades.add(this);
    }

    public void setNomeDificuldade(String nomeDificuldade) {
        this.nomeDificuldade = nomeDificuldade;
    }

    public int getId() {
        return this.id;
    }

    public String getNomeDificuldade() {
        return this.nomeDificuldade;
    }


    public static ArrayList<Dificuldade> getDificuldades() {
        return dificuldades;
    }

    @Override
    public String toString() {
        return "ID: " + this.getId() + " - Dificuldade: " + this.getNomeDificuldade() ;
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
        for (int i = 0; i < dificuldades.size(); i++) {
            Dificuldade c = dificuldades.get(i);
            json.append(String.format("{\"id\": \"%s\",\"nome\": \"%s\"}",
                    c.getId(), c.getNomeDificuldade()));
            if (i < dificuldades.size() - 1) json.append(",");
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
        String nomeDificuldade = body.replaceAll(".*\"nome\"\\s*:\\s*\"([^\"]+)\".*", "$1");
       
       
        new Dificuldade(nomeDificuldade);

        String response = "{\"message\": \"Categoria adicionada com sucesso\"}";
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(201, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
