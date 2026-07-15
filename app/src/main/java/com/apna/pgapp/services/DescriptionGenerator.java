package com.apna.pgapp.services;

import com.apna.pgapp.models.Room;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Auto Property Description Generator
 * Generates natural property descriptions from Room fields using randomized templates.
 */
public class DescriptionGenerator {

    private static final Random random = new Random();

    private static final Map<String, String> LOCATION_BENEFITS = new HashMap<>();
    static {
        LOCATION_BENEFITS.put("Karachi", "Close to commercial areas, schools, and shopping centers");
        LOCATION_BENEFITS.put("Lahore", "Near main boulevards with easy access to facilities");
        LOCATION_BENEFITS.put("Islamabad", "Peaceful sector with modern infrastructure");
        LOCATION_BENEFITS.put("Rawalpindi", "Well-connected area with nearby markets");
        LOCATION_BENEFITS.put("Faisalabad", "In a bustling area with excellent connectivity");
        LOCATION_BENEFITS.put("Multan", "Located near key landmarks and transport hubs");
        LOCATION_BENEFITS.put("Peshawar", "Centrally located with easy access to main roads");
        LOCATION_BENEFITS.put("Quetta", "Quiet neighborhood with scenic surroundings");
    }

    /**
     * Generates a complete property description from a Room object.
     */
    public String generateDescription(Room room) {
        StringBuilder description = new StringBuilder();

        // Opening
        description.append(generateOpening(room));
        description.append("\n\n");

        // Room details
        description.append(generateRoomDetails(room));
        description.append("\n\n");

        // Amenities
        description.append(generateAmenities(room));
        description.append("\n\n");

        // Location benefits
        description.append(generateLocationBenefits(room));
        description.append("\n\n");

        // Call to action
        description.append(generateCallToAction());

        return description.toString();
    }

    private String generateOpening(Room room) {
        String[] templates = {
                "Welcome to this %s %d bedroom %s in the heart of %s!",
                "Discover your perfect home! This %s %d bed %s is located in %s.",
                "Looking for comfort and convenience? This %s %d bedroom %s in %s is ideal!",
                "A beautiful %s %d bedroom %s awaits you in %s!",
                "Your dream home is here! Check out this %s %d bed %s in %s."
        };

        String template = templates[random.nextInt(templates.length)];

        // Determine condition
        String condition = "spacious";
        List<String> features = room.getFeatures();
        if (features != null) {
            for (String f : features) {
                if (f.toLowerCase().contains("furnished")) {
                    condition = "fully furnished";
                    break;
                }
            }
        }

        String type = "property";
        String title = room.getTitle();
        if (title != null) {
            String lower = title.toLowerCase();
            if (lower.contains("apartment") || lower.contains("flat")) {
                type = "apartment";
            } else if (lower.contains("house")) {
                type = "house";
            } else if (lower.contains("room") || lower.contains("pg")) {
                type = "room";
            } else if (lower.contains("studio")) {
                type = "studio";
            }
        }

        String city = room.getCity() != null ? room.getCity() : "your city";

        return String.format(template, condition, room.getBedroomCount(), type, city);
    }

    private String generateRoomDetails(Room room) {
        return String.format(
                "This property features %d comfortable bedroom%s and %d modern bathroom%s, " +
                        "providing ample space for comfortable living.",
                room.getBedroomCount(),
                room.getBedroomCount() != 1 ? "s" : "",
                room.getBathroomCount(),
                room.getBathroomCount() != 1 ? "s" : "");
    }

    private String generateAmenities(Room room) {
        List<String> features = room.getFeatures();
        if (features == null || features.isEmpty()) {
            return "This property comes with essential amenities for comfortable living.";
        }

        StringBuilder text = new StringBuilder("Amenities include: ");
        for (int i = 0; i < features.size(); i++) {
            text.append(features.get(i));
            if (i < features.size() - 2) {
                text.append(", ");
            } else if (i == features.size() - 2) {
                text.append(", and ");
            }
        }
        text.append(".");

        return text.toString();
    }

    private String generateLocationBenefits(Room room) {
        String city = room.getCity();
        String benefit = "Prime location with easy access to main roads";

        if (city != null) {
            for (Map.Entry<String, String> entry : LOCATION_BENEFITS.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(city)) {
                    benefit = entry.getValue();
                    break;
                }
            }
        }

        String area = room.getArea();
        if (area != null && !area.isEmpty()) {
            return "Located in " + area + ", " + city + ". " + benefit + ".";
        }
        return "Location: " + benefit + ".";
    }

    private String generateCallToAction() {
        String[] ctas = {
                "Don't miss this opportunity! Contact now to schedule a viewing.",
                "Book your viewing today and make this your new home!",
                "This won't last long! Reach out now for more details.",
                "Interested? Schedule a visit today and see it for yourself!",
                "Contact the owner now to book a viewing appointment."
        };
        return ctas[random.nextInt(ctas.length)];
    }
}
