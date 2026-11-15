
package service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ImagemProdutoService {

    private static final String API_URL =
            "https://api.openverse.org/v1/images/";

    private static final Path PASTA_IMAGENS =
            Paths.get("imagens", "produtos");

    private static final long TAMANHO_MAXIMO =
            8 * 1024 * 1024;

    private static final String VERSAO_CACHE =
            "UbiDarpioMatch: 2";

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    // Busca e baixa uma imagem compatível com o produto
    public Path buscarEDownloadImagem(
            String nomeProduto,
            String categoria
    ) throws IOException, InterruptedException {

        if (nomeProduto == null || nomeProduto.isBlank()) {
            return null;
        }

        String pasta = normalizarTexto(categoria);

        if (!List.of(
                "hamburgueres",
                "acompanhamentos",
                "bebidas"
        ).contains(pasta)) {

            return null;
        }

        Path diretorio = PASTA_IMAGENS.resolve(pasta);

        Files.createDirectories(diretorio);

        String nomeArquivo = normalizarTexto(nomeProduto);

        // Verifica se existe uma imagem automática já validada.
        Path imagemExistente = localizarImagemExistente(
                diretorio,
                nomeArquivo
        );

        if (imagemExistente != null) {

            System.out.println(
                    "Imagem validada encontrada no cache: "
                            + imagemExistente
            );

            return imagemExistente;
        }

        System.out.println("-----------------------------------");
        System.out.println("Pesquisando imagem para: " + nomeProduto);
        System.out.println("Categoria: " + pasta);

        List<String> consultas = montarConsultas(
                nomeProduto,
                pasta
        );

        if (consultas.isEmpty()) {

            System.out.println(
                    "Não foi possível montar uma pesquisa específica."
            );

            return null;
        }

        JsonObject melhorResultado = null;

        int melhorPontuacao = 0;

        for (String consulta : consultas) {

            System.out.println(
                    "Consulta Openverse: " + consulta
            );

            JsonArray resultados = pesquisar(consulta);

            if (resultados == null) {
                continue;
            }

            System.out.println(
                    "Resultados encontrados: " + resultados.size()
            );

            for (JsonElement elemento : resultados) {

                if (!elemento.isJsonObject()) {
                    continue;
                }

                JsonObject imagem = elemento.getAsJsonObject();

                String titulo = obterTexto(imagem, "title");

                String tags = obterTags(imagem);

                String conteudo = normalizarTexto(
                        titulo + " " + tags
                );

                if (!resultadoPermitido(conteudo, pasta)) {
                    continue;
                }

                int pontuacao = calcularPontuacao(
                        nomeProduto,
                        conteudo,
                        pasta
                );

                String urlImagem = obterTexto(imagem, "url");

                if (pontuacao > melhorPontuacao
                        && !urlImagem.isBlank()) {

                    melhorPontuacao = pontuacao;

                    melhorResultado = imagem;
                }
            }

            // Não precisa continuar pesquisando quando
            // já encontrou uma correspondência forte.
            if (melhorPontuacao >= 12) {
                break;
            }
        }

        // Não aceita resultados genéricos ou pouco relacionados.
        if (melhorResultado == null || melhorPontuacao < 8) {

            System.out.println(
                    "Nenhuma imagem suficientemente compatível encontrada."
            );

            return null;
        }

        System.out.println(
                "Melhor resultado: "
                        + obterTexto(melhorResultado, "title")
                        + " | Pontuação: " + melhorPontuacao
        );

        return baixarImagem(
                melhorResultado,
                diretorio,
                nomeArquivo
        );
    }

    // Localiza uma imagem automática já validada
    private Path localizarImagemExistente(
            Path diretorio,
            String nomeArquivo
    ) throws IOException {

        for (String extensao : List.of(".jpg", ".jpeg", ".png")) {

            Path existente = diretorio.resolve(
                    nomeArquivo + extensao
            );

            if (!Files.exists(existente)) {
                continue;
            }

            Path arquivoCredito = Paths.get(
                    existente.toString() + ".txt"
            );

            // Somente reutiliza arquivos que passaram
            // pela validação da versão atual do serviço.
            if (Files.exists(arquivoCredito)) {

                String conteudo = Files.readString(
                        arquivoCredito,
                        StandardCharsets.UTF_8
                );

                if (conteudo.contains(VERSAO_CACHE)) {

                    return existente;
                }
            }

            // Remove imagens automáticas antigas que ainda
            // não possuem a validação atual.
            System.out.println(
                    "Imagem antiga será reavaliada: " + existente
            );

            Files.deleteIfExists(existente);

            Files.deleteIfExists(arquivoCredito);
        }

        return null;
    }

    // Monta pesquisas específicas conforme o produto
    private List<String> montarConsultas(
            String nomeProduto,
            String categoria
    ) {

        Set<String> consultas = new LinkedHashSet<>();

        String nome = normalizarTexto(nomeProduto)
                .replace("-", " ");

        String palavras = traduzirPalavras(nomeProduto);

        switch (categoria) {

            case "hamburgueres":

                if (contemAlgum(
                        nome,
                        "frango",
                        "chicken"
                )) {

                    consultas.add("chicken burger");
                    consultas.add("chicken hamburger");

                } else if (contemAlgum(
                        nome,
                        "bacon"
                )) {

                    consultas.add("bacon burger");
                    consultas.add("bacon hamburger");

                } else if (contemAlgum(
                        nome,
                        "queijo",
                        "cheddar"
                )) {

                    consultas.add("cheeseburger");
                    consultas.add("cheddar burger");

                } else if (!palavras.isBlank()) {

                    consultas.add(palavras + " burger");
                    consultas.add(palavras + " hamburger");

                } else {

                    consultas.add("hamburger");
                    consultas.add("burger");
                }

                break;

            case "acompanhamentos":

                if (contemAlgum(
                        nome,
                        "batata",
                        "frita",
                        "fritas"
                )) {

                    consultas.add("french fries");
                    consultas.add("potato fries");

                } else if (contemAlgum(nome, "onion", "cebola")) {

                    consultas.add("onion rings");

                } else if (!palavras.isBlank()) {

                    consultas.add(palavras + " side dish");
                    consultas.add(palavras + " food");

                } else {

                    consultas.add("french fries");
                    consultas.add("side dish");
                }

                break;

            case "bebidas":

                if (contemAlgum(
                        nome,
                        "suco",
                        "juice"
                )) {

                    String fruta = obterFruta(nomeProduto);

                    if (!fruta.isBlank()) {

                        consultas.add(fruta + " juice");

                    } else {

                        consultas.add("fresh fruit juice");
                    }

                } else if (contemAlgum(
                        nome,
                        "refrigerante",
                        "soda"
                )) {

                    String marca = traduzirPalavras(nomeProduto);

                    consultas.add(
                            marca.isBlank()
                                    ? "soft drink bottle"
                                    : marca + " soda"
                    );

                } else if (!palavras.isBlank()) {

                    consultas.add(palavras + " drink");
                    consultas.add(palavras + " beverage");

                } else {

                    consultas.add("beverage glass");
                    consultas.add("soft drink bottle");
                }

                break;
        }

        return new ArrayList<>(consultas);
    }

    // Traduz palavras comuns de produtos para inglês
    private String traduzirPalavras(String nomeProduto) {

        String nome = normalizarTexto(nomeProduto);

        List<String> palavras = new ArrayList<>();

        for (String palavra : nome.split("-")) {

            String traducao = switch (palavra) {

                case "frango" -> "chicken";
                case "carne" -> "beef";
                case "uva" -> "grape";
                case "laranja" -> "orange";
                case "morango" -> "strawberry";
                case "limao" -> "lemon";
                case "abacaxi" -> "pineapple";
                case "manga" -> "mango";
                case "maracuja" -> "passionfruit";
                case "bacon" -> "bacon";
                case "queijo" -> "cheese";
                case "cheddar" -> "cheddar";
                case "batata" -> "potato";
                case "cebola" -> "onion";
                case "tomate" -> "tomato";
                case "alface" -> "lettuce";

                default -> palavra;
            };

            if (palavra.length() >= 3
                    && !List.of(
                            "com",
                            "sem",
                            "para",
                            "especial",
                            "tradicional",
                            "lanche",
                            "combo",
                            "hamburguer",
                            "hamburger",
                            "burger",
                            "bebida",
                            "acompanhamento",
                            "suco",
                            "juice",
                            "refrigerante",
                            "soda"
                    ).contains(palavra)
                    && !palavras.contains(traducao)) {

                palavras.add(traducao);
            }
        }

        return String.join(" ", palavras);
    }

    // Identifica a fruta de um suco
    private String obterFruta(String nomeProduto) {

        String nome = normalizarTexto(nomeProduto);

        if (nome.contains("uva")) {
            return "grape";
        }

        if (nome.contains("laranja")) {
            return "orange";
        }

        if (nome.contains("morango")) {
            return "strawberry";
        }

        if (nome.contains("limao")) {
            return "lemon";
        }

        if (nome.contains("abacaxi")) {
            return "pineapple";
        }

        if (nome.contains("manga")) {
            return "mango";
        }

        if (nome.contains("maracuja")) {
            return "passion fruit";
        }

        return "";
    }

    // Consulta a API Openverse
    private JsonArray pesquisar(String consulta)
            throws IOException, InterruptedException {

        String termo = URLEncoder.encode(
                consulta,
                StandardCharsets.UTF_8
        );

        String url = API_URL
                + "?q=" + termo
                + "&page_size=30"
                + "&license_type=commercial"
                + "&extension=jpg,png"
                + "&filter_dead=true"
                + "&mature=false";

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(25))
                .header("User-Agent", "UbiDarpio/1.0")
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> resposta = cliente.send(
                requisicao,
                HttpResponse.BodyHandlers.ofString()
        );

        if (resposta.statusCode() != 200) {

            System.out.println(
                    "Erro Openverse HTTP: " + resposta.statusCode()
            );

            return null;
        }

        JsonObject json = JsonParser.parseString(
                resposta.body()
        ).getAsJsonObject();

        if (!json.has("results")
                || !json.get("results").isJsonArray()) {

            return null;
        }

        return json.getAsJsonArray("results");
    }

    // Rejeita imagens que indicam conteúdo incompatível
    private boolean resultadoPermitido(
            String conteudo,
            String categoria
    ) {

        if (categoria.equals("hamburgueres")) {

            if (contemAlgum(
                    conteudo,
                    "burger-king",
                    "mcdonald",
                    "restaurant-interior",
                    "menu-board",
                    "food-combo",
                    "fast-food-combo"
            )) {

                return false;
            }

            // A imagem precisa apresentar um hambúrguer.
            return contemAlgum(
                    conteudo,
                    "burger",
                    "hamburger",
                    "hamburguer",
                    "cheeseburger"
            );
        }

        if (categoria.equals("acompanhamentos")) {

            if (contemAlgum(
                    conteudo,
                    "restaurant-interior",
                    "menu-board"
            )) {

                return false;
            }

            return contemAlgum(
                    conteudo,
                    "fries",
                    "potato",
                    "onion-rings",
                    "side-dish",
                    "snack"
            );
        }

        if (categoria.equals("bebidas")) {

            if (contemAlgum(
                    conteudo,
                    "restaurant-interior",
                    "menu-board"
            )) {

                return false;
            }

            return contemAlgum(
                    conteudo,
                    "juice",
                    "drink",
                    "beverage",
                    "soda",
                    "soft-drink",
                    "bottle",
                    "glass"
            );
        }

        return false;
    }

    // Calcula a compatibilidade entre produto e imagem
    private int calcularPontuacao(
            String nomeProduto,
            String conteudo,
            String categoria
    ) {

        String nome = normalizarTexto(nomeProduto);

        int pontuacao = 0;

        int palavrasEncontradas = 0;

        // Identifica os termos específicos do produto.
        for (String palavra : traduzirPalavras(nomeProduto).split(" ")) {

            if (palavra.length() < 3) {
                continue;
            }

            if (contemPalavra(conteudo, palavra)) {

                pontuacao += 5;

                palavrasEncontradas++;
            }
        }

        if (categoria.equals("hamburgueres")) {

            if (!contemAlgum(
                    conteudo,
                    "burger",
                    "hamburger",
                    "hamburguer",
                    "cheeseburger"
            )) {

                return 0;
            }

            pontuacao += 4;

            // Produtos de frango precisam mencionar frango.
            if (contemAlgum(nome, "frango", "chicken")
                    && !contemPalavra(conteudo, "chicken")) {

                return 0;
            }

            if (contemAlgum(nome, "bacon")
                    && !contemPalavra(conteudo, "bacon")) {

                return 0;
            }

        } else if (categoria.equals("acompanhamentos")) {

            if (!contemAlgum(
                    conteudo,
                    "fries",
                    "potato",
                    "onion-rings",
                    "side-dish",
                    "snack"
            )) {

                return 0;
            }

            pontuacao += 4;

        } else if (categoria.equals("bebidas")) {

            if (contemAlgum(nome, "suco", "juice")) {

                // Suco de fruta precisa ter o tipo de suco
                // e a fruta identificados na imagem.
                if (!contemPalavra(conteudo, "juice")) {
                    return 0;
                }

                String fruta = obterFruta(nomeProduto);

                if (!fruta.isBlank()
                        && !contemPalavra(conteudo, fruta)) {

                    return 0;
                }

                pontuacao += 6;

            } else {

                if (!contemAlgum(
                        conteudo,
                        "drink",
                        "beverage",
                        "soda",
                        "soft-drink",
                        "bottle",
                        "glass"
                )) {

                    return 0;
                }

                pontuacao += 4;
            }
        }

        // Não aceita imagem que só tenha termos genéricos.
        if (palavrasEncontradas == 0) {
            return 0;
        }

        return pontuacao;
    }

    // Verifica se uma palavra aparece como termo completo
    private boolean contemPalavra(
            String texto,
            String palavra
    ) {

        if (texto == null || palavra == null
                || texto.isBlank() || palavra.isBlank()) {

            return false;
        }

        String textoNormalizado = normalizarTexto(texto);

        String palavraNormalizada = normalizarTexto(palavra);

        for (String termo : textoNormalizado.split("-")) {

            if (termo.equals(palavraNormalizada)) {
                return true;
            }
        }

        return false;
    }

    private boolean contemAlgum(
            String texto,
            String... palavras
    ) {

        for (String palavra : palavras) {

            if (texto.contains(palavra)) {
                return true;
            }
        }

        return false;
    }

    // Baixa a imagem encontrada
    private Path baixarImagem(
            JsonObject imagem,
            Path diretorio,
            String nomeArquivo
    ) throws IOException, InterruptedException {

        String urlImagem = obterTexto(imagem, "url");

        if (!urlImagem.startsWith("https://")
                && !urlImagem.startsWith("http://")) {

            return null;
        }

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(urlImagem))
                .timeout(Duration.ofSeconds(25))
                .header("User-Agent", "UbiDarpio/1.0")
                .header("Accept", "image/jpeg,image/png")
                .GET()
                .build();

        HttpResponse<byte[]> resposta = cliente.send(
                requisicao,
                HttpResponse.BodyHandlers.ofByteArray()
        );

        if (resposta.statusCode() != 200) {

            System.out.println(
                    "Erro ao baixar imagem: HTTP "
                            + resposta.statusCode()
            );

            return null;
        }

        String tipo = resposta.headers()
                .firstValue("Content-Type")
                .orElse("")
                .toLowerCase(Locale.ROOT);

        if (!tipo.startsWith("image/")) {

            System.out.println(
                    "O endereço não retornou uma imagem."
            );

            return null;
        }

        byte[] dados = resposta.body();

        if (dados.length == 0 || dados.length > TAMANHO_MAXIMO) {

            System.out.println(
                    "Imagem vazia ou maior que 8 MB."
            );

            return null;
        }

        String extensao;

        if (tipo.contains("png")) {

            extensao = ".png";

        } else if (tipo.contains("jpeg") || tipo.contains("jpg")) {

            extensao = ".jpg";

        } else {

            System.out.println(
                    "Formato não suportado: " + tipo
            );

            return null;
        }

        Path destino = diretorio.resolve(
                nomeArquivo + extensao
        );

        Files.write(destino, dados);

        salvarCredito(destino, imagem);

        System.out.println(
                "Imagem encontrada e salva: " + destino
        );

        return destino;
    }

    private String obterTexto(
            JsonObject objeto,
            String campo
    ) {

        if (objeto == null
                || !objeto.has(campo)
                || objeto.get(campo).isJsonNull()) {

            return "";
        }

        return objeto.get(campo).getAsString();
    }

    private String obterTags(JsonObject imagem) {

        if (!imagem.has("tags")
                || !imagem.get("tags").isJsonArray()) {

            return "";
        }

        StringBuilder resultado = new StringBuilder();

        for (JsonElement tag : imagem.getAsJsonArray("tags")) {

            if (tag.isJsonObject()) {

                resultado.append(" ")
                        .append(obterTexto(
                                tag.getAsJsonObject(),
                                "name"
                        ));
            }
        }

        return resultado.toString();
    }

    private String normalizarTexto(String texto) {

        if (texto == null) {
            return "";
        }

        return Normalizer.normalize(
                texto.toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD
        )
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    // Guarda os dados de autoria e licença da imagem
    private void salvarCredito(
            Path destino,
            JsonObject imagem
    ) throws IOException {

        String credito =
                VERSAO_CACHE + "\n"
                + "Título: " + obterTexto(imagem, "title") + "\n"
                + "Autor: " + obterTexto(imagem, "creator") + "\n"
                + "Licença: " + obterTexto(imagem, "license") + "\n"
                + "Licença URL: " + obterTexto(imagem, "license_url") + "\n"
                + "Origem: " + obterTexto(imagem, "foreign_landing_url");

        Path arquivoCredito = Paths.get(
                destino.toString() + ".txt"
        );

        Files.writeString(
                arquivoCredito,
                credito,
                StandardCharsets.UTF_8
        );
    }
}
