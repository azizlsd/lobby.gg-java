package org.example;

import java.time.LocalDate;

import org.example.model.User;
import org.example.service.UserService;

public class TestUser {
    public static void main(String[] args) {
        System.out.println("--- Test de la table USER ---");
        
        UserService userService = new UserService();
        
        // On crée un utilisateur de test unique
        String testEmail = "test_" + System.currentTimeMillis() + "@example.com";
        String testUsername = "user_" + System.currentTimeMillis();
        
        User testUser = userService.buildNewUser(
            "NomTest",
            "PrenomTest",
            testUsername,
            testEmail,
            "Password123", // Doit respecter PASSWORD_PATTERN (maj + chiffre + 8 car)
            "client",
            "12345678",
            LocalDate.of(1990, 1, 1),
            "Ceci est une bio de test"
        );

        System.out.println("Tentative d'ajout de l'utilisateur...");
        if (userService.addUser(testUser)) {
            System.out.println("SUCCÈS : L'utilisateur a été ajouté à la base !");
            
            userService.findByEmail(testEmail).ifPresent(user -> {
                System.out.println("Vérification : Utilisateur trouvé avec l'ID " + user.getId());
            });
        } else {
            System.err.println("ÉCHEC : Impossible d'ajouter l'utilisateur. Vérifiez la structure SQL de la table 'user'.");
        }
    }
}
