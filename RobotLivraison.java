public class RobotLivraison extends RobotConnecte {
    private int colisActuel=0;
    protected String destination=null;
    protected boolean enlivraison;
    private final static int ENERGIE_LIVRAISON = 15;
    private final static int ENERGIE_CHARGEMENT = 5;

    public RobotLivraison(String ID, int x, int y, int energie) {
        super(ID, x, y, energie);
        this.colisActuel = 0;
        this.destination = null;
        this.enlivraison = false;
    }
    public String getDestination() {
        return this.destination;
    }

    @Override
    public void effectuerTache() throws RobotException {
        if (!this.enMarche) {
            throw new RobotException("Le robot doit être démarré pour effectuer une tâche.");
        }
    
        if (this.enlivraison) {
            System.out.println("Le robot est en livraison. Veuillez entrer les coordonnées de la destination (x, y) :");
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            System.out.print("x : ");
            int destX = scanner.nextInt();
            System.out.print("y : ");
            int destY = scanner.nextInt();
            this.FaireLivraison(destX, destY);
            scanner.close();
        } else {
            System.out.println("Le robot est en attente. Voulez-vous charger un nouveau colis ? (oui/non)");
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            String reponse = scanner.nextLine().trim().toLowerCase();
    
            if (reponse.equals("oui")) {
                System.out.println("Veuillez entrer la destination du colis :");
                String destination = scanner.nextLine();
                this.chargerColis(destination);
                scanner.close();
            } else {
                this.ajouterHistorique("En attente de colis");
                System.out.println("Le robot est en attente de colis.");
            }
        }
    }

    public void FaireLivraison(int Destx, int Desty) throws RobotException {
        this.verifierEnergie(ENERGIE_LIVRAISON);
        this.deplacer(Destx, Desty);
        this.consommerEnergie(ENERGIE_LIVRAISON);
        this.enlivraison = false;
        this.ajouterHistorique("Livraison terminee a " + this.destination);
        this.destination = null;
    }

    public void deplacer(int x, int y) throws RobotException {
        int distance = (int) Math.round(Math.sqrt(Math.pow(x - this.x, 2) + Math.pow(y - this.y, 2)));
        if (distance > 100) {
            throw new RobotException("La distance est supérieure à 100 unités.");
        }
        double energieRequise = distance * 0.3; 
        this.verifierEnergie((int) Math.ceil(energieRequise)); 
        this.verifierMaintenance(); 
        int heuresParcourues = (int) Math.ceil(distance / 10); 
        this.heuresUtilisation += heuresParcourues;
        this.consommerEnergie((int) Math.ceil(energieRequise));
        this.x = x;
        this.y = y;
        this.ajouterHistorique("Deplacement vers (" + x + ", " + y + ") sur une distance de " + distance + " unités.");
    }

    public void chargerColis(String destination) throws RobotException {
        if (this.enlivraison) {
            throw new RobotException("Le robot est déjà en livraison.");
        }
        if (this.destination!= null) {
            throw new RobotException("Le robot transporte déjà un colis.");
        }
    
        this.verifierEnergie(ENERGIE_CHARGEMENT);
    
        this.colisActuel++;; 
        this.destination = destination;
        this.consommerEnergie(ENERGIE_CHARGEMENT);
        this.ajouterHistorique("Colis charge pour la destination : " + destination);
    }

    @Override
    public String toString() {
        return "RobotLivraison [ID: " + this.ID +
               ", Position: (" + this.x + ", " + this.y + ")" +
               ", Énergie: " + this.energie + "%" +
               ", Heures: " + this.heuresUtilisation +
               ", Colis numéro: " + (this.colisActuel) +
               ", Destination: " + (this.destination != null ? this.destination : "Aucune") +
               ", Connecté: " + (this.enMarche ? "Oui" : "Non") + "]";
    }
}
