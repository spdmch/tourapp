package tour.system.entity;

public class ExcursionTour extends TourPackage {
    private int sitesCount;

    public ExcursionTour() {}
    public ExcursionTour(String id, String name, String country, String city,
                         int days, double pricePerDay, String transport,
                         String food, double rating, String description, int sitesCount) {
        super(id, name, country, city, days, pricePerDay, transport, food, rating, description);
        this.sitesCount = sitesCount;
    }
    @Override public String getTourType() { return "EXCURSION"; }
    public int getSitesCount() { return sitesCount; }
    public void setSitesCount(int s) { this.sitesCount = s; }
}
