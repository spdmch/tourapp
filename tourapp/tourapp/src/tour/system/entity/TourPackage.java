package tour.system.entity;

public abstract class TourPackage {
    protected String id;
    protected String name;
    protected String country;
    protected String city;
    protected int days;
    protected double pricePerDay;
    protected String transport;   // PLANE, BUS, TRAIN, SHIP
    protected String food;        // ALL_INCLUSIVE, BREAKFAST, NONE
    protected double rating;
    protected String description;

    public TourPackage() {}

    public TourPackage(String id, String name, String country, String city,
                       int days, double pricePerDay, String transport,
                       String food, double rating, String description) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.city = city;
        this.days = days;
        this.pricePerDay = pricePerDay;
        this.transport = transport;
        this.food = food;
        this.rating = rating;
        this.description = description;
    }

    public abstract String getTourType();

    public double calculateTotalPrice() {
        double base = pricePerDay * days;
        double transportSurcharge = switch (transport) {
            case "PLANE" -> base * 0.25;
            case "SHIP"  -> base * 0.20;
            case "TRAIN" -> base * 0.10;
            default      -> 0;
        };
        double foodSurcharge = switch (food) {
            case "ALL_INCLUSIVE" -> days * 60.0;
            case "BREAKFAST"     -> days * 20.0;
            default              -> 0;
        };
        return base + transportSurcharge + foodSurcharge;
    }

    public String getTransportLabel() {
        return switch (transport) {
            case "PLANE" -> "✈ Літак";
            case "BUS"   -> "🚌 Автобус";
            case "TRAIN" -> "🚂 Потяг";
            case "SHIP"  -> "🚢 Корабель";
            default      -> transport;
        };
    }

    public String getFoodLabel() {
        return switch (food) {
            case "ALL_INCLUSIVE" -> "🍽 All-Inclusive";
            case "BREAKFAST"     -> "☕ Сніданок";
            case "NONE"          -> "— Без харчування";
            default              -> food;
        };
    }

    public String getId()          { return id; }
    public String getName()        { return name; }
    public String getCountry()     { return country; }
    public String getCity()        { return city; }
    public int getDays()           { return days; }
    public double getPricePerDay() { return pricePerDay; }
    public String getTransport()   { return transport; }
    public String getFood()        { return food; }
    public double getRating()      { return rating; }
    public String getDescription() { return description; }

    public void setId(String id)                   { this.id = id; }
    public void setName(String name)               { this.name = name; }
    public void setCountry(String country)         { this.country = country; }
    public void setCity(String city)               { this.city = city; }
    public void setDays(int days)                  { this.days = days; }
    public void setPricePerDay(double p)           { this.pricePerDay = p; }
    public void setTransport(String transport)     { this.transport = transport; }
    public void setFood(String food)               { this.food = food; }
    public void setRating(double rating)           { this.rating = rating; }
    public void setDescription(String description) { this.description = description; }
}
