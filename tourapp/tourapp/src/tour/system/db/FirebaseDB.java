package tour.system.db;

import tour.system.entity.*;

import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.regex.*;

public class FirebaseDB {

    private static final String FIREBASE_URL = "https://tourapp-4ae44-default-rtdb.firebaseio.com";

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static String get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(FIREBASE_URL + path + ".json")).GET().build();
        return HTTP.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String put(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(FIREBASE_URL + path + ".json"))
                .PUT(HttpRequest.BodyPublishers.ofString(json)).header("Content-Type", "application/json").build();
        return HTTP.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String post(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(FIREBASE_URL + path + ".json"))
                .POST(HttpRequest.BodyPublishers.ofString(json)).header("Content-Type", "application/json").build();
        return HTTP.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static void delete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(FIREBASE_URL + path + ".json")).DELETE().build();
        HTTP.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static String extractStr(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\n", "\n") : "";
    }

    private static String extractNum(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"?([-0-9]+[.,]?[0-9]*)").matcher(json);
        if (m.find()) {
            return m.group(1).replace(",", ".");
        }
        return "0";
    }

    private static List<String> extractObjects(String json) {
        List<String> list = new ArrayList<>();
        if (json == null || json.equals("null") || json.trim().isEmpty()) return list;

        int targetDepth = json.trim().startsWith("[") ? 1 : 2;
        int depth = 0, start = -1;
        boolean inQuotes = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) inQuotes = !inQuotes;
            if (!inQuotes) {
                if (c == '{') {
                    depth++;
                    if (depth == targetDepth) start = i;
                } else if (c == '}') {
                    if (depth == targetDepth && start != -1) {
                        list.add(json.substring(start, i + 1));
                        start = -1;
                    }
                    depth--;
                }
            }
        }
        return list;
    }

    public static void saveUser(User user) throws Exception {
        String json = String.format(Locale.US,
                "{\"uid\":\"%s\",\"login\":\"%s\",\"password\":\"%s\",\"name\":\"%s\",\"email\":\"%s\",\"role\":\"%s\"}",
                user.getUid(), esc(user.getLogin()), esc(user.getPassword()),
                esc(user.getName()), esc(user.getEmail()), user.getRole());
        put("/users/" + user.getUid(), json);
    }

    private static User parseUser(String json) {
        String uid = extractStr(json, "uid");
        String login = extractStr(json, "login");
        String pass = extractStr(json, "password");
        String name = extractStr(json, "name");
        String email = extractStr(json, "email");
        String role = extractStr(json, "role");

        if (role.isEmpty()) role = "CLIENT";
        if (uid.isEmpty()) uid = "recovered-" + UUID.randomUUID().toString().substring(0, 5);
        if (login.isEmpty()) return null;

        return new User(uid, login, pass, name, email, role);
    }

    public static List<User> loadUsers() throws Exception {
        String body = get("/users");
        List<User> list = new ArrayList<>();
        for (String block : extractObjects(body)) {
            User u = parseUser(block);
            if (u != null) list.add(u);
        }
        return list;
    }

    public static User findUserByLogin(String login, String password) throws Exception {
        for (User u : loadUsers()) {
            if (u.getLogin().equals(login) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    public static boolean loginExists(String login) throws Exception {
        return loadUsers().stream().anyMatch(u -> u.getLogin().equals(login));
    }

    public static boolean emailExists(String email) throws Exception {
        return loadUsers().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    public static void deleteUser(String uid) throws Exception {
        delete("/users/" + uid);
    }

    public static void saveTour(TourPackage tour) throws Exception {
        String json = String.format(Locale.US,
                "{\"id\":\"%s\",\"name\":\"%s\",\"country\":\"%s\",\"city\":\"%s\"," +
                        "\"days\":%d,\"pricePerDay\":%.2f,\"transport\":\"%s\",\"food\":\"%s\"," +
                        "\"rating\":%.1f,\"description\":\"%s\",\"tourType\":\"%s\"}",
                tour.getId(), esc(tour.getName()), esc(tour.getCountry()), esc(tour.getCity()),
                tour.getDays(), tour.getPricePerDay(), tour.getTransport(), tour.getFood(),
                tour.getRating(), esc(tour.getDescription()), tour.getTourType());
        put("/tours/" + tour.getId(), json);
    }

    private static TourPackage parseTour(String json) {
        try {
            String id = extractStr(json,"id"), name = extractStr(json,"name"),
                    country = extractStr(json,"country"), city = extractStr(json,"city"),
                    transport = extractStr(json,"transport"), food = extractStr(json,"food"),
                    desc = extractStr(json,"description"), type = extractStr(json,"tourType");

            if (id.isEmpty()) return null;

            int days = (int) Double.parseDouble(extractNum(json,"days"));
            double ppd = Double.parseDouble(extractNum(json,"pricePerDay"));
            double rating = Double.parseDouble(extractNum(json,"rating"));

            return switch (type) {
                case "EXCURSION" -> new ExcursionTour(id,name,country,city,days,ppd,transport,food,rating,desc,5);
                case "CRUISE"    -> new CruiseTour(id,name,country,city,days,ppd,transport,food,rating,desc,"Ship",5);
                case "MEDICAL"   -> new MedicalTour(id,name,country,city,days,ppd,transport,food,rating,desc,"Treatment");
                case "SHOPPING"  -> new ShoppingTour(id,name,country,city,days,ppd,transport,food,rating,desc,"Malls");
                default          -> new RestTour(id,name,country,city,days,ppd,transport,food,rating,desc,"SANDY");
            };
        } catch (Exception e) {
            System.err.println("Помилка парсингу туру: " + e.getMessage() + " у JSON: " + json);
            return null;
        }
    }

    public static List<TourPackage> loadTours() throws Exception {
        String body = get("/tours");
        List<TourPackage> list = new ArrayList<>();
        for (String block : extractObjects(body)) {
            TourPackage t = parseTour(block);
            if (t != null) list.add(t);
        }
        return list;
    }

    public static void deleteTour(String id) throws Exception {
        delete("/tours/" + id);
    }

    public static void saveBooking(Booking b) throws Exception {
        String json = String.format(Locale.US,
                "{\"id\":\"%s\",\"userUid\":\"%s\",\"tourId\":\"%s\"," +
                        "\"tourName\":\"%s\",\"date\":\"%s\",\"status\":\"%s\",\"totalPrice\":%.2f}",
                b.getId(), b.getUserUid(), b.getTourId(),
                esc(b.getTourName()), b.getDate(), b.getStatus(), b.getTotalPrice());
        put("/bookings/" + b.getId(), json);
    }

    private static Booking parseBooking(String json) {
        try {
            return new Booking(
                    extractStr(json,"id"), extractStr(json,"userUid"), extractStr(json,"tourId"),
                    extractStr(json,"tourName"), extractStr(json,"date"), extractStr(json,"status"),
                    Double.parseDouble(extractNum(json,"totalPrice"))
            );
        } catch (Exception e) { return null; }
    }

    public static List<Booking> loadBookings() throws Exception {
        String body = get("/bookings");
        List<Booking> list = new ArrayList<>();
        for (String block : extractObjects(body)) {
            Booking bk = parseBooking(block);
            if (bk != null) list.add(bk);
        }
        return list;
    }

    public static void deleteBooking(String id) throws Exception {
        delete("/bookings/" + id);
    }

    public static void initDefaultData() {
        try {
            List<User> users = loadUsers();
            if (users.stream().noneMatch(u -> "ADMIN".equals(u.getRole()))) {
                saveUser(new User("admin-001", "admin", "admin123", "Адміністратор", "admin@tour.ua", "ADMIN"));
            }

            if (loadTours().isEmpty()) {
                seedTours();
            }
        } catch (Exception e) {
            System.err.println("Firebase init error: " + e.getMessage());
        }
    }

    private static void seedTours() throws Exception {
        String[][] data = {
                {"1","Грецький рай","Греція","Санторіні","7","120","PLANE","ALL_INCLUSIVE","4.8","Відпочинок на вулканічних островах Греції","REST"},
                {"2","Турецька Рів'єра","Туреччина","Анталія","10","85","PLANE","ALL_INCLUSIVE","4.6","All-inclusive на узбережжі Анталії","REST"}
        };
        for (String[] d : data) {
            String id = "tour-" + d[0];
            double ppd = Double.parseDouble(d[5]);
            double rating = Double.parseDouble(d[8]);
            int days = Integer.parseInt(d[4]);

            TourPackage t = switch (d[10]) {
                case "REST"      -> new RestTour(id,d[1],d[2],d[3],days,ppd,d[6],d[7],rating,d[9],"SANDY");
                case "EXCURSION" -> new ExcursionTour(id,d[1],d[2],d[3],days,ppd,d[6],d[7],rating,d[9],5);
                case "CRUISE"    -> new CruiseTour(id,d[1],d[2],d[3],days,ppd,d[6],d[7],rating,d[9],"MSC",10);
                case "MEDICAL"   -> new MedicalTour(id,d[1],d[2],d[3],days,ppd,d[6],d[7],rating,d[9],"Мінеральні води");
                default          -> new ShoppingTour(id,d[1],d[2],d[3],days,ppd,d[6],d[7],rating,d[9],"Premium malls");
            };
            saveTour(t);
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    public static boolean isConnected() {
        try { get("/ping"); return true; } catch (Exception e) { return false; }
    }
}