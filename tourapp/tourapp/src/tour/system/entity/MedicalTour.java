package tour.system.entity;

public class MedicalTour extends TourPackage {
    private String treatment;

    public MedicalTour() {}
    public MedicalTour(String id, String name, String country, String city,
                       int days, double pricePerDay, String transport,
                       String food, double rating, String description, String treatment) {
        super(id, name, country, city, days, pricePerDay, transport, food, rating, description);
        this.treatment = treatment;
    }
    @Override public String getTourType() { return "MEDICAL"; }
    public String getTreatment() { return treatment; }
    public void setTreatment(String t) { this.treatment = t; }
}
