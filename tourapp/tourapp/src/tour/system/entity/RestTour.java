package tour.system.entity;

public class RestTour extends TourPackage {
    private String beachType;

    public RestTour() {}
    public RestTour(String id, String name, String country, String city,
                    int days, double pricePerDay, String transport,
                    String food, double rating, String description, String beachType) {
        super(id, name, country, city, days, pricePerDay, transport, food, rating, description);
        this.beachType = beachType;
    }
    @Override public String getTourType() { return "REST"; }
    public String getBeachType() { return beachType; }
    public void setBeachType(String b) { this.beachType = b; }
}
