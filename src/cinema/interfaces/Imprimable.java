package cinema.interfaces;

/**
 * Interface définissant le contrat d'impression
 * Toute entité imprimable doit implémenter cette interface
 */
public interface Imprimable {

    /**
     * Génère et imprime le document (ticket)
     */
    void imprimer();

    /**
     * Génère le contenu textuel du document
     * @return le contenu formaté pour impression
     */
    String genererContenuImpression();

    /**
     * Retourne le titre du document imprimé
     * @return titre du document
     */
    String getTitreDocument();
}