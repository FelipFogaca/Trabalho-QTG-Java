package trabalhoQuaseTudoGostoso;

import java.util.ArrayList;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Usuario implements HttpHandler {
    private int id;
    private String nome;
    private String email;
    private String dataNascimento;
    private int cep;
    private String genero;
    private String senha;
    private int salt;
    private String dataInscricao;
    private String uuid;

    private static ArrayList<Usuario> usuarios = new ArrayList<>();
    private static int contador = 1;

    public Usuario() {}

    public Usuario(
        String nome,
        String email,
        String dataNascimento,
        int cep,
        String genero,
        String senha,
        int salt,
        String dataInscricao,
        String uuid
    ) {
        this.id = contador++;
        this.nome = nome;
        this.email = email;
        this.dataNascimento = dataNascimento;
        this.cep = cep;
        this.genero = genero;
        this.senha = senha;
        this.salt = salt;
        this.dataInscricao = dataInscricao;
        this.uuid = uuid;

        usuarios.add(this);
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getDataNascimento() { return dataNascimento; }
    public int getCep() { return cep; }
    public String getGenero() { return genero; }
    public String getSenha() { return senha; }
    public int getSalt() { return salt; }
    public String getDataInscricao() { return dataInscricao; }
    public String getUuid() { return uuid; }

    public void setId(int id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setEmail(String email) { this.email = email; }
    public void setDataNascimento(String dataNascimento) { this.dataNascimento = dataNascimento; }
    public void setCep(int cep) { this.cep = cep; }
    public void setGenero(String genero) { this.genero = genero; }
    public void setSenha(String senha) { this.senha = senha; }
    public void setSalt(int salt) { this.salt = salt; }
    public void setDataInscricao(String dataInscricao) { this.dataInscricao = dataInscricao; }
    public void setUuid(String uuid) { this.uuid = uuid; }

    public static ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    @Override
    public String toString() {
        return "Id:" + id +
               " Nome:" + nome +
               " Email:" + email +
               " Data Nascimento:" + dataNascimento +
               " CEP:" + cep +
               " Gênero:" + genero +
               " Senha:" + senha +
               " Salt:" + salt +
               " Data Inscrição:" + dataInscricao +
               " UUID:" + uuid;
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
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(405, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < usuarios.size(); i++) {
            Usuario u = usuarios.get(i);
            json.append(String.format(
                "{\"id\": \"%d\", \"nome\": \"%s\", \"email\": \"%s\", \"cep\": \"%d\", \"genero\": \"%s\", \"senha\": \"%s\", \"dataNascimento\": \"%s\", \"salt\": %d, \"dataInscricao\": \"%s\", \"uuid\": \"%s\"}",
                u.getId(), u.getNome(), u.getEmail(), u.getCep(), u.getGenero(), u.getSenha(), u.getDataNascimento(), u.getSalt(), u.getDataInscricao(), u.getUuid()
            ));
            if (i < usuarios.size() - 1) json.append(",");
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

        // Parse simples com regex
        String nome = body.replaceAll(".*\"nome\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String email = body.replaceAll(".*\"email\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String dataNascimento = body.replaceAll(".*\"dataNascimento\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String cep = body.replaceAll(".*\"cep\"\\s*:\\s*\"?(\\d+)\"?.*", "$1");
        String genero = body.replaceAll(".*\"genero\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String senha = body.replaceAll(".*\"senha\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String salt = body.replaceAll(".*\"salt\"\\s*:\\s*\"?(\\d+)\"?.*", "$1");
        String dataInscricao = body.replaceAll(".*\"dataInscricao\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String uuid = body.replaceAll(".*\"uuid\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        new Usuario(
            nome,
            email,
            dataNascimento,
            Integer.parseInt(cep),
            genero,
            senha,
            Integer.parseInt(salt),
            dataInscricao,
            uuid
        );

        String response = "{\"message\": \"Usuário adicionado com sucesso\"}";
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(201, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}