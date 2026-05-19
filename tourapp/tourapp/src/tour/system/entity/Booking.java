package tour.system.entity;

public class Booking {
    private String id;
    private String userUid;
    private String tourId;
    private String tourName;
    private String date;
    private String status;
    private double totalPrice;

    public Booking() {}
    public Booking(String id, String userUid, String tourId, String tourName,
                   String date, String status, double totalPrice) {
        this.id = id; this.userUid = userUid; this.tourId = tourId;
        this.tourName = tourName; this.date = date;
        this.status = status; this.totalPrice = totalPrice;
    }

    public String getId()        { return id; }
    public String getUserUid()   { return userUid; }
    public String getTourId()    { return tourId; }
    public String getTourName()  { return tourName; }
    public String getDate()      { return date; }
    public String getStatus()    { return status; }
    public double getTotalPrice(){ return totalPrice; }

    public void setId(String id)             { this.id = id; }
    public void setUserUid(String u)         { this.userUid = u; }
    public void setTourId(String t)          { this.tourId = t; }
    public void setTourName(String n)        { this.tourName = n; }
    public void setDate(String d)            { this.date = d; }
    public void setStatus(String s)          { this.status = s; }
    public void setTotalPrice(double p)      { this.totalPrice = p; }
}
