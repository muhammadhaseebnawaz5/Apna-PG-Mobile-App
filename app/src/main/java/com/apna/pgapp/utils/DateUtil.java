package com.apna.pgapp.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DateUtil {
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private static final SimpleDateFormat DISPLAY_FORMAT =
            new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private static final SimpleDateFormat TIME_FORMAT =
            new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public static String formatDate(long timestamp) {
        return DISPLAY_FORMAT.format(new Date(timestamp));
    }

    public static String formatTime(long timestamp) {
        return TIME_FORMAT.format(new Date(timestamp));
    }

    public static String getCurrentDate() {
        return DATE_FORMAT.format(new Date());
    }

    public static boolean datesOverlap(String start1, String end1, String start2, String end2) {
        try {
            Date s1 = DATE_FORMAT.parse(start1);
            Date e1 = DATE_FORMAT.parse(end1);
            Date s2 = DATE_FORMAT.parse(start2);
            Date e2 = DATE_FORMAT.parse(end2);
            return !(e1.before(s2) || s1.after(e2));
        } catch (ParseException e) {
            return false;
        }
    }

    public static String getRelativeTime(long timestamp) {
        long diff = System.currentTimeMillis() - timestamp;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        long days = TimeUnit.MILLISECONDS.toDays(diff);
        long weeks = days / 7;
        long months = days / 30;
        long years = days / 365;

        if (seconds < 60) return "Just now";
        else if (minutes < 60) return minutes + " min ago";
        else if (hours < 24) return hours + "h ago";
        else if (days == 1) return "Yesterday";
        else if (days < 7) return days + " days ago";
        else if (weeks < 4) return weeks + (weeks == 1 ? " week ago" : " weeks ago");
        else if (months < 12) return months + (months == 1 ? " month ago" : " months ago");
        else return years + (years == 1 ? " year ago" : " years ago");
    }

    public static String formatDateForDisplay(String dateString) {
        // Input format of the date string
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        // Desired output format
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        try {
            // Parse the input string into a Date object
            Date date = inputFormat.parse(dateString);
            // Format the Date object into the desired output string
            return outputFormat.format(date);
        } catch (ParseException e) {
            // If parsing fails, print the stack trace and return the original string
            e.printStackTrace();
            return dateString; // Fallback to the original string
        }
    }

    public static long getDaysBetween(String startDateStr, String endDateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date startDate = sdf.parse(startDateStr);
            Date endDate = sdf.parse(endDateStr);
            long diffInMillis = Math.abs(endDate.getTime() - startDate.getTime());
            // Adding 1 to make the period inclusive of the start and end dates.
            return TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS) + 1;
        } catch (ParseException e) {
            e.printStackTrace();
            return 0; // Return 0 if parsing fails
        }
    }
}


