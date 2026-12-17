package com.attendrix.app.util;

public final class GeoUtils {
    private static final double EARTH_RADIUS_METERS = 6_371_000d;

    private GeoUtils() {
    }

    public static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double dPhi = Math.toRadians(lat2 - lat1);
        double dLambda = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dPhi / 2d) * Math.sin(dPhi / 2d)
                + Math.cos(phi1) * Math.cos(phi2) * Math.sin(dLambda / 2d) * Math.sin(dLambda / 2d);
        double c = 2d * Math.atan2(Math.sqrt(a), Math.sqrt(1d - a));
        return EARTH_RADIUS_METERS * c;
    }

    public static boolean insideGeofence(double lat, double lng, double centerLat, double centerLng, double radiusMeters) {
        if (radiusMeters <= 0d || Double.isNaN(lat) || Double.isNaN(lng)) {
            return false;
        }
        return distanceMeters(lat, lng, centerLat, centerLng) <= radiusMeters;
    }
}
