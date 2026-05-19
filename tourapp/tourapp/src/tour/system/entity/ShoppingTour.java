package tour.system.entity;

public class ShoppingTour extends TourPackage {
    private String mallsInfo;

    public ShoppingTour() {}
    public ShoppingTour(String id, String name, String country, String city,
                        int days, double pricePerDay, String transport,
                        String food, double rating, String description, String mallsInfo) {
        super(id, name, country, city, days, pricePerDay, transport, food, rating, description);
        this.mallsInfo = mallsInfo;
    }
    @Override public String getTourType() { return "SHOPPING"; }
    public String getMallsInfo() { return mallsInfo; }
    public void setMallsInfo(String m) { this.mallsInfo = m; }
}
