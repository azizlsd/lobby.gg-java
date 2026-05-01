package org.example.service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Service pour filtrer les mots interdits (bad words) dans les commentaires et posts.
 */
public class BadWordsService {
    private final Set<String> badWords;
    private final Pattern badWordsPattern;

    public BadWordsService() {
        // Liste des mots interdits à filtrer
        this.badWords = new HashSet<>(Arrays.asList(
            "connard", "salaud", "débile", "con", "putain", "merde",
            "foutre", "chier", "bâtard", "espèce", "connasse",
            "crétin", "imbécile", "nul", "pourri", "pourrave",
            "pédé", "grosse", "gros", "noob", "trash",
            "arnaquer", "vol", "voler", "prostitué",
            "asshole", "bastard", "bitches", "bitch", "damn", "dammit",
            "freakin", "freaking", "fucking", "fuck", "jackass", "piss",
            "shit", "shitty", "stupid", "sucker", "sucks", "wtf",
            "nigga", "nigger", "retard", "gay", "faggot",
            "sexe", "porn", "porno", "xxx"
        ));

        // Créer un pattern regex pour les bad words (insensible à la casse)
        this.badWordsPattern = createBadWordsPattern();
    }

    /**
     * Crée un pattern regex pour tous les bad words
     */
    private Pattern createBadWordsPattern() {
        String pattern = "\\b(" + String.join("|", badWords) + ")\\b";
        return Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
    }

    /**
     * Vérifie si un texte contient des mots interdits.
     * Retourne true si des bad words sont trouvés, false sinon.
     */
    public boolean containsBadWords(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return badWordsPattern.matcher(text).find();
    }

    /**
     * Filtre les mots interdits en les remplaçant par des astérisques.
     * Exemple : "tu es débile" -> "tu es *****"
     */
    public String filterBadWords(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        return badWordsPattern.matcher(text).replaceAll(match -> {
            String word = match.group();
            return "*".repeat(word.length());
        });
    }

    /**
     * Récupère la liste de tous les bad words détectés dans un texte.
     */
    public Set<String> getBadWordsInText(String text) {
        Set<String> foundBadWords = new HashSet<>();
        if (text == null || text.isEmpty()) {
            return foundBadWords;
        }

        var matcher = badWordsPattern.matcher(text);
        while (matcher.find()) {
            foundBadWords.add(matcher.group().toLowerCase());
        }
        return foundBadWords;
    }

    /**
     * Ajoute un mot à la liste des mots interdits.
     */
    public void addBadWord(String word) {
        if (word != null && !word.isEmpty()) {
            badWords.add(word.toLowerCase());
        }
    }

    /**
     * Supprime un mot de la liste des mots interdits.
     */
    public void removeBadWord(String word) {
        if (word != null) {
            badWords.remove(word.toLowerCase());
        }
    }

    /**
     * Retourne la taille de la liste des bad words.
     */
    public int getBadWordsCount() {
        return badWords.size();
    }

    /**
     * Obtient la liste complète des mots interdits (pour l'administration).
     */
    public Set<String> getAllBadWords() {
        return new HashSet<>(badWords);
    }
}
