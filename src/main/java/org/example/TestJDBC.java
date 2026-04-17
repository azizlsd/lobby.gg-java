package org.example;

import org.example.database.MyConnection;
import org.example.model.Personne;
import org.example.service.ServicePersonne;

import java.util.List;

public class TestJDBC {
    public static void main(String[] args) {
        // 1. Tester la connexion (le singleton l'affiche lors de l'instanciation)
        MyConnection con = MyConnection.getInstance();
        if (con.getConnection() != null) {
            System.out.println("Connexion réussie !");
        } else {
            System.err.println("Échec de la connexion ! Vérifiez si votre base 'first_project' existe.");
            return;
        }

        // 2. Initialiser le service
        ServicePersonne service = new ServicePersonne();

        // 3. Exemple CRUD
        System.out.println("\n--- AJOUT ---");
        Personne p1 = new Personne("Dupont", "Jean");
        service.ajouter(p1);

        System.out.println("\n--- AFFICHAGE TOUS ---");
        List<Personne> liste = service.afficherAll();
        liste.forEach(System.out::println);

        if (!liste.isEmpty()) {
            Personne first = liste.get(0);
            
            System.out.println("\n--- MODIFICATION (ID: " + first.getId() + ") ---");
            first.setNom("Durant");
            service.modifier(first);

            System.out.println("\n--- SUPPRESSION (ID: " + first.getId() + ") ---");
            // service.supprimer(first.getId()); // Commenté pour garder des données de test
        }

        System.out.println("\n--- AFFICHAGE FINAL ---");
        service.afficherAll().forEach(System.out::println);
    }
}
