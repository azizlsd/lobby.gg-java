package org.example.service;

import org.example.model.Post;
import java.awt.Desktop;
import java.net.URI;

/**
 * Service pour partager des posts vers Twitter.
 * Utilise Twitter Web Intent pour ouvrir la fenêtre de composition.
 */
public class TwitterService {

    /**
     * Partage un post vers Twitter en ouvrant Twitter Web Intent.
     * Retourne true si l'ouverture a réussi, false sinon.
     */
    public boolean sharePostToTwitter(Post post) {
        if (post == null || post.getTitre() == null || post.getContenu() == null) {
            System.err.println("Le post n'a pas de titre ou de contenu.");
            return false;
        }

        try {
            // Obtenir l'URL d'intention Twitter
            String shareUrl = getTwitterShareUrl(post);
            
            // Ouvrir dans le navigateur par défaut
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(new URI(shareUrl));
                    System.out.println("Fenêtre de partage Twitter ouverte !");
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Construit le texte du tweet à partir du post.
     * Les tweets sont limités à 280 caractères.
     */
    private String buildTweetText(Post post) {
        String titre = post.getTitre() != null ? post.getTitre() : "";
        String contenu = post.getContenu() != null ? post.getContenu() : "";
        
        // Construire un tweet attractif
        String tweet = titre + "\n\n" + contenu;
        
        // Limiter à 280 caractères
        if (tweet.length() > 280) {
            tweet = tweet.substring(0, 277) + "...";
        }

        // Ajouter hashtags/mention de plateforme optionnel
        if (tweet.length() < 250) {
            tweet += "\n\n#LobbyGG #Gaming";
        }

        return tweet;
    }

    /**
     * Construit une URL de partage Twitter pour une publication (fallback simple).
     * Utile si l'utilisateur veut partager manuellement.
     */
    public String getTwitterShareUrl(Post post) {
        if (post == null) return "https://twitter.com/intent/tweet";
        
        String text = buildTweetText(post);
        // URL encode
        String encodedText = text.replace(" ", "%20").replace("\n", "%0A");
        return "https://twitter.com/intent/tweet?text=" + encodedText + "&url=https://lobbygaming.gg";
    }
}
