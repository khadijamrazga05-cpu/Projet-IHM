package cinema.interfaces;
public interface Reservable {
    
    /**
     * @param nombrePlaces le nombre de places souhaitées
     * @return true si les places sont disponibles
     */
    boolean estDisponible(int nombrePlaces);

    /**
     * @param nombrePlaces le nombre de places à réserver
     */
    void reserver(int nombrePlaces);

    /**
     * @param nombrePlaces le nombre de places à libérer
     */
    void annulerReservation(int nombrePlaces);

    /**
     * @return nombre de places disponibles
     */
    int getPlacesDisponibles();
}