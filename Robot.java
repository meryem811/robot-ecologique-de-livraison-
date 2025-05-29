import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.time.Duration;

abstract class Robot {
    // Attributs
    protected String ID;
    protected int x;
    protected int y;
    protected int energie;
    protected int heuresUtilisation;
    protected boolean enMarche;
    protected List<String> historiqueActions = new ArrayList<>();
    protected LocalDateTime dernierMomentActif;
    private Thread surveillanceInactivite; // Mode veille (idee 1)
    private boolean surveiller; // Mode veille (idee 1)
    private Thread rechargementSolaire; // Rechargement solaire (idee 2)
    private boolean rechargerSolaire; // IRechargement solaire (idee 2)

    public Robot(String ID, int x, int y, int energie) {
        this.ID = ID;
        this.x = x;
        this.y = y;
        this.energie = energie;
        this.heuresUtilisation = 0;
        this.enMarche = false;
        this.dernierMomentActif = LocalDateTime.now();
        this.ajouterHistorique("Robot créé");
    }
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    int getX() {
        return x;
    }
    int getY() {
        return y;
    }
    int getEnergie() {
        return energie;
    }

    public void ajouterHistorique(String action) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH :mm :ss", Locale.FRENCH);
        String formattedTime = now.format(formatter);

        historiqueActions.add(formattedTime + " " + action);
        this.dernierMomentActif = now;
    }

    public void verifierEnergie(int energieRequise) throws EnergieInsuffisanteException {
        if (energie < energieRequise) {
            throw new EnergieInsuffisanteException("Energie insuffisante pour effectuer cette action.");
        }
    }

    public void verifierMaintenance() throws MaintenanceRequiseException {
        if (enMarche && heuresUtilisation >= 100) {
            throw new MaintenanceRequiseException("Maintenance requise.");
        }
    }

    public void demarrer() throws RobotException {
        if (energie < 10) {
            throw new RobotException("Energie insuffisante pour démarrer le robot.");
        } else {
            this.enMarche = true;
            setPosition(0, 0);
            this.ajouterHistorique("Robot démarré");
            this.lancerSurveillanceInactivite(); // Mode veille (idee 1)
            this.lancerRechargementSolaire(); // Rechargement solaire (idee 2)
        }
    }

    public void arreter() {
        this.enMarche = false;
        this.ajouterHistorique("Robot arrêté");
        this.x=0;
        this.y=0;
        this.arreterSurveillanceInactivite(); // Mode veille (idee 1)
        this.arreterRechargementSolaire(); // Rechargement solaire (idee 2)
    }

    public void consommerEnergie(int quantite) {
        int restant = this.energie - quantite;
        if (restant < 0) {
            this.energie = 0;
        } else {
            this.energie = restant;
        }
    }

    public void recharger(int quantite) {
        this.energie += quantite;
        if (this.energie > 100) {
            this.energie = 100;
        }
    }

    public abstract void deplacer(int x, int y) throws RobotException;

    public abstract void effectuerTache() throws RobotException;

    public String getHistorique() {
        String historique = "";
        for (String action : historiqueActions) {
            historique += action + "\n";
        }
        return historique;
    }

    @Override
    public String toString() {
        return "RobotIndistruel [ID : " + this.ID + " ,Position : (" + this.x + "," + this.y + ") ,Energie : " + this.energie + "% ,Heures : " + this.heuresUtilisation + "]";
    }


    // Mode veille Methodes (idee 1) 
    public void lancerSurveillanceInactivite() {
        this.surveiller = true;
        this.surveillanceInactivite = new Thread(() -> {
            while (surveiller) {
                try {
                    Thread.sleep(1000); 
                    verifierInactivite();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        this.surveillanceInactivite.start();
    }

    public void arreterSurveillanceInactivite() {
        this.surveiller = false;
        if (this.surveillanceInactivite != null) {
            this.surveillanceInactivite.interrupt();
        }
    }

    public void verifierInactivite() {
        if (this.enMarche) {
            LocalDateTime maintenant = LocalDateTime.now();
            Duration dureeInactivite = Duration.between(this.dernierMomentActif, maintenant);

            if (dureeInactivite.toMinutes() > 10) {
                this.arreter();
                this.ajouterHistorique("Robot arrêté automatiquement après 30 minutes d'inactivité.");
                System.out.println("Le robot a été arrêté automatiquement après 30 minutes d'inactivité.");
            }
        }
    }


    
    // Rechargement solaire Methodes (idee 2)
    public void lancerRechargementSolaire() {
        this.rechargerSolaire = true;
        this.rechargementSolaire = new Thread(() -> {
            while (rechargerSolaire) {
                try {
                    LocalDateTime maintenant = LocalDateTime.now();
                    int heure = maintenant.getHour();

                    // Vérifier si l'heure est entre 6h et 18h
                    if (heure >= 6 && heure < 18) {
                        Thread.sleep(5 * 60 * 1000); // chaque 5 minutes (en millisecondes)
                        this.recharger(1); // Recharger de 1%
                        this.ajouterHistorique("Rechargement solaire : +1% d'énergie.");
                        System.out.println("Rechargement solaire : +1% d'énergie.");
                    } else {
                        Thread.sleep(60 * 1000); // Vérifier toutes les minutes en dehors des heures de jour
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        this.rechargementSolaire.start();
    }

    public void arreterRechargementSolaire() {
        this.rechargerSolaire = false;
        if (this.rechargementSolaire != null) {
            this.rechargementSolaire.interrupt();
        }
    }
}
