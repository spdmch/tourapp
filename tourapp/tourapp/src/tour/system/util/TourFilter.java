package tour.system.util;

import tour.system.entity.TourPackage;
import java.util.*;
import java.util.stream.*;

public class TourFilter {

    public enum SortBy { PRICE, DAYS, RATING, NAME, TOUR_TYPE }

    public static List<TourPackage> filter(
            List<TourPackage> tours,
            String query,
            double minPrice, double maxPrice,
            int minDays, int maxDays,
            String transport,   // "" = any
            String food,        // "" = any
            String tourType     // "" = any
    ) {
        return tours.stream()
            .filter(t -> {
                if (!query.isBlank()) {
                    String q = query.toLowerCase();
                    if (!t.getName().toLowerCase().contains(q) &&
                        !t.getCountry().toLowerCase().contains(q) &&
                        !t.getCity().toLowerCase().contains(q)) return false;
                }
                double total = t.calculateTotalPrice();
                if (total < minPrice || total > maxPrice) return false;
                if (t.getDays() < minDays || t.getDays() > maxDays) return false;
                if (!transport.isBlank() && !t.getTransport().equals(transport)) return false;
                if (!food.isBlank() && !t.getFood().equals(food)) return false;
                if (!tourType.isBlank() && !t.getTourType().equals(tourType)) return false;
                return true;
            })
            .collect(Collectors.toList());
    }

    public static List<TourPackage> sort(List<TourPackage> tours, SortBy by, boolean asc) {
        Comparator<TourPackage> cmp = switch (by) {
            case PRICE     -> Comparator.comparingDouble(TourPackage::calculateTotalPrice);
            case DAYS      -> Comparator.comparingInt(TourPackage::getDays);
            case RATING    -> Comparator.comparingDouble(TourPackage::getRating);
            case NAME      -> Comparator.comparing(TourPackage::getName);
            case TOUR_TYPE -> Comparator.comparing(TourPackage::getTourType);
        };
        if (!asc) cmp = cmp.reversed();
        return tours.stream().sorted(cmp).collect(Collectors.toList());
    }

    public static List<TourPackage> recommend(
            List<TourPackage> tours,
            double budget,
            int preferredDays,
            String preferredTransport,
            String preferredFood
    ) {
        return tours.stream()
            .filter(t -> t.calculateTotalPrice() <= budget)
            .filter(t -> Math.abs(t.getDays() - preferredDays) <= 3)
            .filter(t -> preferredTransport.isBlank() || t.getTransport().equals(preferredTransport))
            .filter(t -> preferredFood.isBlank() || t.getFood().equals(preferredFood))
            .sorted(Comparator.comparingDouble(TourPackage::getRating).reversed())
            .limit(5)
            .collect(Collectors.toList());
    }

    public static String tourTypeLabel(String type) {
        return switch (type) {
            case "REST"      -> "🏖 Відпочинок";
            case "EXCURSION" -> "🏛 Екскурсія";
            case "MEDICAL"   -> "💊 Лікування";
            case "SHOPPING"  -> "🛍 Шопінг";
            case "CRUISE"    -> "🚢 Круїз";
            default          -> type;
        };
    }
}
