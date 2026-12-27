package tn.esprit.catalogue;

public class ListingNotFoundException extends RuntimeException {
    public ListingNotFoundException(String id) {
        super("Listing introuvable : " + id);
    }
}
