abstract class RobotConnecte extends Robot implements Connectable {
    protected boolean connecte;
    protected String reseauConnecte;

    public RobotConnecte(String ID,int x,int y, int energie) {
        super(ID,x,y, energie);
        this.connecte = false;
        this.reseauConnecte = null;
    }

    public void connecter(String reseau) throws RobotException {
        this.verifierEnergie(5);
        this.verifierMaintenance();
        this.connecte = true;
        this.reseauConnecte = reseau;
        this.consommerEnergie(5);
        this.ajouterHistorique("Robot connecte au reseau " + reseau);

    }

    public void deconnecter() {
        this.connecte = false;
        this.reseauConnecte = null;
        this.ajouterHistorique("Robot deconnecte du reseau");
    }

    public void envoyerDonnees(String donnees) throws RobotException {
        this.verifierEnergie(3);
        this.verifierMaintenance();
        if (!this.connecte) {
            throw new RobotException("Le robot n'est pas connecte au reseau.");
        }
        this.consommerEnergie(3);
        this.ajouterHistorique("Donnees envoye: " + donnees);
    }

    public abstract void deplacer(int x, int y)throws RobotException ;
    public abstract void effectuerTache()throws RobotException ;
    
}
