package trabalhoQuaseTudoGostoso;

import java.util.ArrayList;

// Importações para o servidor HTTP
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Receita implements HttpHandler {
    private int id;
    private String titulo;
    private Usuario criador;
    private Categoria categoria;
    private Dificuldade dificuldade;
    private Preparo preparo;

    public static ArrayList<Receita> receitas = new ArrayList<>();
    private static int contador = 1;

    public Receita() {

    }

    public Receita(int id, String titulo, Usuario criador, Categoria categoria, Dificuldade dificuldade, Preparo preparo) {
        this.id = contador++;
        this.titulo = titulo;
        this.criador = criador;
        this.categoria = categoria;
        this.dificuldade = dificuldade;
        this.preparo = preparo;

        receitas.add(this);
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Usuario getCriador() {
        return criador;
    }

    public Categoria getCategoria(){
        return categoria;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public Preparo getPreparo() {
        return preparo;
    }


    public void getTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void getCriador(Usuario criador) {
        this.criador = criador;
    }

    public void getCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
    
    public void getDificuldade(Dificuldade dificuldade) {
        this.dificuldade = dificuldade;
    }

    public void getPreparo(Preparo preparo) {
        this.preparo = preparo;
    }


    public static ArrayList<Receita> getReceitas() {
        return receitas;
    }

    @Override
    public String toString() {
        return "ID: " + id + "\nTitulo: " + titulo + "\nCriador: " + criador + "\nCategoria: "
                + categoria + "\nDificuldade: " + dificuldade + "\nPreparo: " + preparo ;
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
        for (int i = 0; i < receitas.size(); i++) {
            Receita r = receitas.get(i);
            json.append(String.format("{\"titulo\": \"%s\", \"criador\": \"%s\", \"categoria\": \"%s\",\"dificuldade\": \"%s\", \"preparo\": \"%s\",}",
                    r.getTitulo(), r.getCriador(), r.getCategoria(), r.getDificuldade(), r.getPreparo()));
            if (i < receitas.size() - 1)
                json.append(",");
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
        // Exemplo de entrada: {"nome":"Prato Brasileiro","ingredientes":"Arroz,
        // Feijão","modoPreparo":"Cozinhar tudo junto"}
        String titulo = body.replaceAll(".*\"titulo\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        String idUsuario = body.replaceAll(".*\"idUsuario\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        Usuario usuario = null;
        for(Usuario u : Usuario.getUsuarios()) {
            if (u.getId() == Integer.parseInt(idUsuario)) {
                usuario = u;
            }
        }

        String idDificuldade = body.replaceAll(".*\"idDificuldade\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        Dificuldade dificuldade = null;
        for(Dificuldade d : Dificuldade.getDificuldades()) {
            if (d.getId() == Integer.parseInt(idDificuldade)) {
                dificuldade = d;
            }
        }

        String idCategoria = body.replaceAll(".*\"idCategoria\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        Categoria categoria = null;
        for(Categoria c : Categoria.getCategorias()) {
            if (c.getId() == Integer.parseInt(idCategoria)) {
                categoria = c;
            }
        }
        String idPreparo = body.replaceAll(".*\"idPreaparo\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        Preparo preparo = null;
        for(Preparo p : Preparo.getPreparos()) {
            if (p.getId() == Integer.parseInt(idPreparo)) {
                preparo = p;
            }
        }

        new Receita(id, titulo, usuario, categoria, dificuldade, preparo);

        String response = "{\"message\": \"Receita adicionada com sucesso\"}";
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(201, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
