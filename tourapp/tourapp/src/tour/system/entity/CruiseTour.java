package tour.system.entity;

public class CruiseTour extends TourPackage {
    private String shipName;
    private int portsCount;

    public CruiseTour() {}
    public CruiseTour(String id, String name, String country, String city,
                      int days, double pricePerDay, String transport,
                      String food, double rating, String description,
                      String shipName, int portsCount) {
        super(id, name, country, city, days, pricePerDay, transport, food, rating, description);
        this.shipName = shipName;
        this.portsCount = portsCount;
    }
    @Override public String getTourType() { return "CRUISE"; }
    public String getShipName() { return shipName; }
    public int getPortsCount() { return portsCount; }
    public void setShipName(String s) { this.shipName = s; }
    public void setPortsCount(int p) { this.portsCount = p; }
}
