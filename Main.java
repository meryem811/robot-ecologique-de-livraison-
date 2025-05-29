import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new InterfaceRobotLivraison().setVisible(true);
        });
    }
}

class InterfaceRobotLivraison extends JFrame {
    private RobotLivraison robot;
    private JLabel etatRobotLabel;
    private JLabel heureLabel;
    private PanelCarte panelCarte;
    private JTextArea historiqueArea;
    private Timer timerHeure;

    public InterfaceRobotLivraison() {
        setTitle("Interface Robot de Livraison");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        robot = new RobotLivraison("R2D2", 0, 0, 100);

        setLayout(new BorderLayout());

        // Panel pour l'état du robot et l'heure
        JPanel topPanel = new JPanel(new BorderLayout());
        
        etatRobotLabel = new JLabel(robot.toString());
        topPanel.add(etatRobotLabel, BorderLayout.WEST);
        
        heureLabel = new JLabel(getHeureActuelle(), JLabel.CENTER);
        heureLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(heureLabel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);

        // Panel pour carte et historique
        JPanel centerPanel = new JPanel(new GridLayout(1, 2));
        
        panelCarte = new PanelCarte();
        panelCarte.setRobotPosition(robot.getX(), robot.getY());
        centerPanel.add(panelCarte);
        
        // Zone d'historique
        historiqueArea = new JTextArea();
        historiqueArea.setEditable(false);
        centerPanel.add(new JScrollPane(historiqueArea));
        
        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 3, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        creerBouton(buttonPanel, "Démarrer", e -> demarrerRobot());
        creerBouton(buttonPanel, "Arrêter", e -> arreterRobot());
        creerBouton(buttonPanel, "Mettre en Veille", e -> mettreEnVeille());
        
        creerBouton(buttonPanel, "Connecter", e -> connecterRobot());
        creerBouton(buttonPanel, "Déconnecter", e -> deconnecterRobot());
        creerBouton(buttonPanel, "Recharger", e -> rechargerRobot());
        
        creerBouton(buttonPanel, "Charger Colis", e -> chargerColis());
        creerBouton(buttonPanel, "Faire Livraison", e -> faireLivraison());
        creerBouton(buttonPanel, "Recharge Solaire", e -> lancerRechargeSolaire());
        
        creerBouton(buttonPanel, "Effectuer Tâche", e -> effectuerTache());
        creerBouton(buttonPanel, "Afficher Historique", e -> afficherHistorique());
        creerBouton(buttonPanel, "Afficher État", e -> afficherEtat());

        add(buttonPanel, BorderLayout.SOUTH);

        // Mettre à jour l'heure
        timerHeure = new Timer(1000, e -> {
            heureLabel.setText(getHeureActuelle());
            panelCarte.setHeure(LocalDateTime.now().getHour());
            panelCarte.repaint();
        });
        timerHeure.start();

        mettreAJourAffichage();
    }

    private void creerBouton(JPanel panel, String texte, ActionListener action) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("Arial", Font.PLAIN, 14));
        bouton.setBackground(new Color(240, 240, 240));
        bouton.addActionListener(action);
        panel.add(bouton);
    }

    private String getHeureActuelle() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return now.format(formatter);
    }

    private void demarrerRobot() {
        try {
            robot.demarrer();
            JOptionPane.showMessageDialog(this, "Robot démarré avec succès");
            mettreAJourAffichage();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void arreterRobot() {
        robot.arreter();
        JOptionPane.showMessageDialog(this, "Robot arrêté");
        mettreAJourAffichage();
    }

    private void connecterRobot() {
        if (robot.enMarche==false) {
            JOptionPane.showMessageDialog(this, "Le robot doit être démarré pour se connecter", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            robot.connecter("RéseauPrincipal");
            JOptionPane.showMessageDialog(this, "Robot connecté au réseau");
            mettreAJourAffichage();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deconnecterRobot() {
        robot.deconnecter();
        JOptionPane.showMessageDialog(this, "Robot déconnecté");
        mettreAJourAffichage();
    }

    public void chargerColis() {
        String destination = JOptionPane.showInputDialog(this, "Entrez la destination du colis:");
        if (destination != null && !destination.isEmpty()) {
            try {
                String xStr = JOptionPane.showInputDialog(this, "Coordonnée X:");
                String yStr = JOptionPane.showInputDialog(this, "Coordonnée Y:");
                
                if (xStr != null && yStr != null) {
                    int destX = Integer.parseInt(xStr);
                    int destY = Integer.parseInt(yStr);
                    robot.chargerColis(destination);
                    panelCarte.setDestination(destX,destY ,destination);
                    JOptionPane.showMessageDialog(this, "Colis chargé pour: " + destination);
                    mettreAJourAffichage();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void faireLivraison() {
        try {if (robot.enMarche==false) {
            JOptionPane.showMessageDialog(this, "Le robot doit être démarré pour faire une livraison", "Erreur", JOptionPane.ERROR_MESSAGE);}
            
            if (robot.destination!= null) {
            int x = panelCarte.getDestX();
            int y = panelCarte.getDestY();

            if (x !=-1 && y != -1) {
                robot.FaireLivraison(x, y);
                setPosition(x, y);
                JOptionPane.showMessageDialog(this, "Livraison effectuée à (" + x + "," + y + ")");
                mettreAJourAffichage();
                robot.destination = null; 
            } else {
                JOptionPane.showMessageDialog(this, "Aucune destination définie", "Erreur", JOptionPane.ERROR_MESSAGE);}
        } else {
            JOptionPane.showMessageDialog(this, "Aucun colis à livrer", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setPosition(int x, int y) {
        robot.setPosition(x, y);
        panelCarte.setRobotPosition(x, y);
        mettreAJourAffichage();
    }

    private void afficherHistorique() {
        mettreAJourAffichage();
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(robot.getHistorique())), "Historique", JOptionPane.PLAIN_MESSAGE);
    }

    public void afficherEtat() {
        JOptionPane.showMessageDialog(this, robot.toString(), "État du robot", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mettreEnVeille() {
        robot.arreter();
        robot.ajouterHistorique("Robot mis en veille manuellement");
        robot.setPosition(0, 0); 
        panelCarte.setRobotPosition(0, 0); 
        panelCarte.setDestination(-1,-1 ,null);
        JOptionPane.showMessageDialog(this, "Robot mis en veille");
        mettreAJourAffichage();
    }

    public void rechargerRobot() {
        String input = JOptionPane.showInputDialog(this, "Entrez le pourcentage de recharge:");
        if (input != null && robot.energie<100) {
            try {
                int taux = Integer.parseInt(input);
                robot.recharger(taux);
                robot.ajouterHistorique("Recharge manuelle de " + taux + "%");
                mettreAJourAffichage();
                JOptionPane.showMessageDialog(this, "Robot rechargé de " + taux + "%");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Veuillez entrer un nombre valide", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }else{JOptionPane.showMessageDialog(this, "la batterie est deja 100%", "Erreur", JOptionPane.ERROR_MESSAGE);}
            mettreAJourAffichage();
    }

    public void lancerRechargeSolaire() {
        try {if(robot.enMarche==true) {
            LocalDateTime maintenant = LocalDateTime.now();
            int heure = maintenant.getHour();
            if (heure >= 6 && heure < 18){
            robot.lancerRechargementSolaire();
            robot.ajouterHistorique("Recharge solaire démarrée");
            JOptionPane.showMessageDialog(this, "Recharge solaire activée (+1% toutes les 5 minutes entre 6h et 18h)");}
            else {
                JOptionPane.showMessageDialog(this, "La recharge solaire n'est pas disponible pendant la nuit entre 18h et 6h", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }else{JOptionPane.showMessageDialog(this, "Le robot doit être démarré pour activer la recharge solaire", "Erreur", JOptionPane.ERROR_MESSAGE);}
            mettreAJourAffichage();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Le robot doit être démarré pour activer la recharge solaire","Erreur",JOptionPane.ERROR_MESSAGE);
        }
    }

    public void effectuerTache() {
        try {
            if (!robot.enMarche){
                JOptionPane.showMessageDialog(this,"Le robot doit être démarré pour effectuer une tâche.","Erreur",JOptionPane.ERROR_MESSAGE);
            }
        
            if (robot.destination != null) {
                JOptionPane.showMessageDialog(this,"Le robot a deja chargé le colis et il va faire la livraison","notif",JOptionPane.ERROR_MESSAGE);
                this.faireLivraison();
            } 
            else {
                String reponse = JOptionPane.showInputDialog(this, "Le robot est en attente. Voulez-vous charger un nouveau colis ? (oui/non)");
                reponse = reponse.toLowerCase();
                if (reponse.equals("oui")) {
                    this.chargerColis();
            }
            mettreAJourAffichage();}}
        catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE); }
    }

    private void mettreAJourAffichage() {
        etatRobotLabel.setText(robot.toString());
        historiqueArea.setText(robot.getHistorique());
        panelCarte.setEnergie(robot.getEnergie());
        panelCarte.repaint();
    }

}

class PanelCarte extends JPanel {
    private int robotX=-1, robotY=-1;
    private int destX = -1, destY = -1;
    private String destNom = "";
    private int energie;
    private int heure;

    public PanelCarte() {
        setPreferredSize(new Dimension(400, 400));
        setBorder(BorderFactory.createLineBorder(Color.BLACK));
    }

    public int getDestX() { return destX; }
    public int getDestY() { return destY; }

    public void setHeure(int heure) {
        this.heure = heure;
    }

    public void setRobotPosition(int x, int y) {
        this.robotX = x;
        this.robotY = y;
        repaint();
    }

    public void setDestination(int x, int y, String nom) {
        this.destX = x;
        this.destY = y;
        this.destNom = nom;
        repaint();
    }

    public void setEnergie(int energie) {
        this.energie = energie;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Fond jour/nuit
        if (heure >= 6 && heure < 18) {
            setBackground(new Color(255, 255, 200)); // Jaune  pour le jour
        } else {
            setBackground(new Color(50, 50, 80)); // Bleu pour nuit
        }

        // Dessiner la destination 
        if (destX != -1 && destY != -1) {
            g.setColor(Color.RED);
            g.fillRect(destX, destY, 20, 20);
            g.setColor(heure >= 6 && heure < 18 ? Color.BLACK : Color.WHITE);
            g.drawString(destNom, destX + 25, destY + 15);
        }

        //  le robot
        g.setColor(Color.GREEN);
        g.fillRect(robotX, robotY, 30, 30);
        
        // Barre d'énergie
        int energieHeight = (int)(30 * (energie / 100.0));
        g.setColor(energie > 20 ? Color.GREEN : Color.RED);
        g.fillRect(robotX + 35, robotY + 30 - energieHeight, 10, energieHeight);
        
        // Position robot
        g.setColor(heure >= 6 && heure < 18 ? Color.BLACK : Color.WHITE);
        g.drawString("(" + robotX + "," + robotY + ")", robotX, robotY + 45);
    }
}