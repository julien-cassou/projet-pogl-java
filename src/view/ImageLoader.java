package view;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.net.URL;

public class ImageLoader {
    public static final ImageIcon CASE_BASE = charger("case_base.png");
    public static final ImageIcon CASE_CRASH = charger("case_crash.png");
    public static final ImageIcon CASE_OASIS = charger("case_oasis.png");
    public static final ImageIcon CASE_PISTE = charger("case_piste.png");
    public static final ImageIcon CASE_TUNNEL = charger("case_tunnel.jpg");
    public static final ImageIcon CASE_OEIL = charger("case_oeil.png");
    public static final ImageIcon CASE_NONEXPLOREE = charger("case_nonExploree.png");
    // CASE INDICE
    public static final ImageIcon INDICE_LIGNE_BOUSSOLE = charger("case_indiceLig_boussole.png");
    public static final ImageIcon INDICE_COL_BOUSSOLE = charger("case_indiceCol_boussole.png");
    public static final ImageIcon INDICE_LIGNE_CRISTAL = charger("case_indiceLig_cristal.png");
    public static final ImageIcon INDICE_COL_CRISTAL = charger("case_indiceCol_cristal.png");
    public static final ImageIcon INDICE_LIGNE_GYRO = charger("case_indiceLig_gyro.png");
    public static final ImageIcon INDICE_COL_GYRO = charger("case_indiceCol_gyro.png");
    public static final ImageIcon INDICE_LIGNE_PROP = charger("case_indiceLig_prop.png");
    public static final ImageIcon INDICE_COL_PROP = charger("case_indiceCol_prop.png");
    // EQUIPEMENTS
    public static final ImageIcon BLASTER_IMG = chargerBrut("blasteur.png");
    public static final ImageIcon JETPACK_IMG = chargerBrut("jetpack.png");
    public static final ImageIcon VISION_IMG = chargerBrut("vision.png");
    public static final ImageIcon BOUCLIER_IMG = chargerBrut("bouclier.png");
    // AVATARS
    public static final ImageIcon AVATAR_EXPLORATEUR = chargerBrut("explorateur.jpg");
    public static final ImageIcon AVATAR_PORTEUSEDEAU = chargerBrut("porteuseDeau.jpg");
    public static final ImageIcon AVATAR_SURVIVANT = chargerBrut("survivant.jpg");
    public static final ImageIcon AVATAR_ARCHEOLOGUE = chargerBrut("archeologue.jpg");



    /**
     * Méthode auxiliaire qui permet le chargement des images en statique
     * @param nom le nom du fichier de l'image
     * @return l'ImageIcon générer par le pdf/png.
     */
    private static ImageIcon charger(String nom) {
        URL url = ImageLoader.class.getResource("/" + nom);
        if (url == null) {
            System.err.println("ERREUR : Impossible de trouver " + nom);
            return null;
        }
        ImageIcon icone = new ImageIcon(url);
        Image img = icone.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /**
     * Même méthode, la seule nuance c'est qu'on ne redimenssione pas l'image
     * pour éviter un léger manque de performance au premier chargement.
     * @param nom le nom du fichier de l'image
     * @return l'ImageIcon générer par le pdf/png.
     */
    private static ImageIcon chargerBrut(String nom) {
        URL url = ImageLoader.class.getResource("/" + nom);
        if (url == null) {
            System.err.println("ERREUR : Impossible de trouver " + nom);
            return null;
        }
        return new ImageIcon(url);
    }

    /**
     * Méthode auxiliaire utilisé par VueEquipement, cela permet d'éviter les lags à chaque update
     * (là où le redimenssionnage se faisait avant). On le fait une seule est unique fois pour
     * les 4 types de PNG.
     * @param src L'image que l'on souhaite redimenssioner
     * @param taille que l'on veut donner à cette image.
     * @return la nouvelle image avec les dimensions passés en paramètre.
     */
    public static ImageIcon redimensionner(ImageIcon src, int taille) {
        return new ImageIcon(src.getImage().getScaledInstance(taille, taille, Image.SCALE_SMOOTH));
    }
}