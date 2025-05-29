
"""public class Main {
    public static void main(String[] args) {
        try {
            // Initialisation du robot
            RobotLivraison robotLivraison = new RobotLivraison("R2D2", 0, 0, 100);

            System.out.println(robotLivraison);

            robotLivraison.demarrer();
            System.out.println("Robot démarré.");

            robotLivraison.connecter("WiFi");
            System.out.println("Robot connecté au réseau WiFi");

            robotLivraison.chargerColis("Paris");
            System.out.println("Colis chargé pour la destination : Paris");

            robotLivraison.FaireLivraison(10, 20);
            System.out.println("Livraison effectuée.");

            robotLivraison.envoyerDonnees("Livraison terminée avec succès.");
            System.out.println("Données envoyées.");

            robotLivraison.deconnecter();
            System.out.println("Robot déconnecté du réseau.");

            robotLivraison.arreter();
            System.out.println("Robot arrêté.");

            System.out.println(robotLivraison);

            System.out.println("Historique des actions :");
            System.out.println(robotLivraison.getHistorique());

        } catch (RobotException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
        
    }
}"""
        
        

