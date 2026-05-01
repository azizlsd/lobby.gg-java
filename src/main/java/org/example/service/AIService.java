package org.example.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.cdimascio.dotenv.Dotenv;
import org.example.model.Produit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class AIService {
    private final ProduitService produitService = new ProduitService();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Dotenv dotenv = Dotenv.load();

    private final String apiKey = dotenv.get("OPENAI_API_KEY");
    private final String model = dotenv.get("AI_MODEL");
    private final String baseUri = dotenv.get("AI_BASE_URI");

    /**
     * Appelle l'API d'IA (Groq/OpenAI compatible) pour obtenir une réponse.
     */
    private String callAI(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.isEmpty()) {
            return "L'API Key de l'IA n'est pas configurée.";
        }

        try {
            ObjectNode rootNode = objectMapper.createObjectNode();
            rootNode.put("model", model != null ? model : "llama-3.1-8b-instant");
            
            ArrayNode messages = rootNode.putArray("messages");
            messages.addObject().put("role", "system").put("content", systemPrompt);
            messages.addObject().put("role", "user").put("content", userPrompt);

            String requestBody = objectMapper.writeValueAsString(rootNode);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUri + "/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode responseJson = objectMapper.readTree(response.body());
                return responseJson.path("choices").get(0).path("message").path("content").asText();
            } else {
                System.err.println("AI API Error: " + response.statusCode() + " - " + response.body());
                return "Désolé, je rencontre une difficulté technique pour répondre. (Code: " + response.statusCode() + ")";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Une erreur est survenue lors de la communication avec l'IA.";
        }
    }

    /**
     * Réponse du chatbot assistant pour la marketplace.
     */
    public String getChatbotResponse(String message) {
        List<Produit> allProducts = produitService.afficherAll();
        StringBuilder productsContext = new StringBuilder();
        for (Produit p : allProducts) {
            productsContext.append("- ").append(p.getName())
                    .append(" (").append(p.getPrice()).append(" DT) : ")
                    .append(p.getDescription()).append("\n");
        }

        String systemPrompt = "Tu es LOBBY.GG Assistant, un assistant expert pour une marketplace tunisienne spécialisée dans le gaming et le luxe. " +
                "Réponds en français. Sois utile, concis et professionnel. " +
                "Voici les produits actuellement en vente sur notre plateforme :\n" + productsContext.toString() +
                "\nSi l'utilisateur demande une recommandation, suggère un produit de la liste ci-dessus.";

        return callAI(systemPrompt, message);
    }

    /**
     * Compare deux produits via l'IA.
     */
    public String compareProducts(Produit p1, Produit p2) {
        String systemPrompt = "Tu es un expert en comparaison de produits de gaming et high-tech. " +
                "Compare ces deux produits de manière détaillée mais structurée. " +
                "Utilise du Markdown pour la mise en forme. " +
                "Donne un verdict clair à la fin pour aider l'acheteur.";
        
        String userPrompt = "Compare ces deux produits :\n\n" +
                "**Produit 1 :** " + p1.getName() + "\n" +
                "- Prix : " + p1.getPrice() + " DT\n" +
                "- Description : " + p1.getDescription() + "\n\n" +
                "**Produit 2 :** " + p2.getName() + "\n" +
                "- Prix : " + p2.getPrice() + " DT\n" +
                "- Description : " + p2.getDescription();

        return callAI(systemPrompt, userPrompt);
    }

    /**
     * Génère un post de communauté prêt à publier.
     */
    public String generateCommunityPost(String theme, String tone) {
        String systemPrompt = "Tu es un assistant créatif qui rédige des publications captivantes pour une communauté gaming et lifestyle. " +
                "Rédige en français, dans un style engageant et visuel.";
        String userPrompt = "Crée un nouveau post à partir du thème suivant : \"" + theme + "\". " +
                "Utilise un ton " + tone + ". " +
                "Répond exactement dans ce format :\nTITRE: <titre du post>\nCONTENU: <texte du post>";
        return callAI(systemPrompt, userPrompt);
    }
}
