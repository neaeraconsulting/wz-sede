package com.wydot.message_generator.utilities;

import java.util.ArrayList;
import java.util.List;

import org.geojson.LngLatAlt;

public final class PathHistoryCompression {
    private static final double EARTH_RADIUS_METERS = 6_371_000;
    private static final double WGS84_FLATTENING = 1 / 298.257223563;
    private static final double ALLOWABLE_ERROR_METERS = 30;
    private static final double SMALL_DELTA_HEADING_RADIANS = 0.01;
    private static final double CHORD_LENGTH_THRESHOLD_METERS = 10_000;
    private static final double MAX_ESTIMATED_RADIUS_METERS = 8_388_607;

    private PathHistoryCompression() {
    }

    public static double getChordLength(LngLatAlt point1, LngLatAlt point2) {
        double longitude1 = Math.toRadians(point1.getLongitude());
        double latitude1 = Math.toRadians(point1.getLatitude());
        double longitude2 = Math.toRadians(point2.getLongitude());
        double latitude2 = Math.toRadians(point2.getLatitude());

        double cosineDistance = Math.cos(latitude1) * Math.cos(latitude2) * Math.cos(longitude1 - longitude2)
                + Math.sin(latitude1) * Math.sin(latitude2);
        if (cosineDistance >= -1 && cosineDistance <= 1) {
            return EARTH_RADIUS_METERS * Math.acos(cosineDistance);
        }

        double deltaLatitude = latitude2 - latitude1;
        double deltaLongitude = longitude2 - longitude1;
        double haversine = Math.sin(deltaLatitude / 2) * Math.sin(deltaLatitude / 2)
                + Math.cos(latitude1) * Math.cos(latitude2)
                        * Math.sin(deltaLongitude / 2) * Math.sin(deltaLongitude / 2);
        double centralAngle = 2 * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
        return EARTH_RADIUS_METERS * centralAngle;
    }

    public static List<LngLatAlt> generateCompressedPath(List<LngLatAlt> path) {
        if (path.size() <= 3) {
            return path;
        }

        int startIndex = 3;
        LngLatAlt startingPoint = path.get(startIndex - 2);
        LngLatAlt previousPoint = path.get(startIndex - 1);
        LngLatAlt nextPoint = path.get(startIndex);
        List<LngLatAlt> compressedPath = new ArrayList<>();
        compressedPath.add(path.get(startIndex - 3));
        compressedPath.add(path.get(startIndex - 2));

        int stopIndex = path.size() - 1;
        for (int i = startIndex; i < path.size(); i++) {
            boolean evaluateCurve = true;
            double actualChordLength = getChordLength(startingPoint, nextPoint);
            double actualError = 0;
            double estimatedRadius = 0;

            if (actualChordLength > CHORD_LENGTH_THRESHOLD_METERS) {
                actualError = ALLOWABLE_ERROR_METERS + 1;
                evaluateCurve = false;
            }

            double startingHeading = getHeading(path.get(i - 3), startingPoint);
            double nextHeading = getHeading(previousPoint, nextPoint);
            double deltaHeadingDegrees = Math.abs(nextHeading - startingHeading);
            if (deltaHeadingDegrees > 180) {
                deltaHeadingDegrees = 360 - deltaHeadingDegrees;
            }
            double deltaHeadingRadians = Math.abs(Math.toRadians(deltaHeadingDegrees));

            if (deltaHeadingRadians < SMALL_DELTA_HEADING_RADIANS && evaluateCurve) {
                actualError = 0;
                estimatedRadius = MAX_ESTIMATED_RADIUS_METERS;
                evaluateCurve = false;
            } else if (evaluateCurve) {
                estimatedRadius = actualChordLength / (2 * Math.sin(deltaHeadingRadians / 2));
            }

            if (evaluateCurve) {
                double distanceToChord = estimatedRadius * Math.cos(deltaHeadingRadians / 2);
                actualError = estimatedRadius - distanceToChord;
            }

            if (actualError > ALLOWABLE_ERROR_METERS) {
                compressedPath.add(path.get(i - 1));
                startingPoint = path.get(i - 1);
                previousPoint = path.get(i);
                if (i < stopIndex) {
                    nextPoint = path.get(i + 1);
                }
            } else {
                if (i < stopIndex) {
                    nextPoint = path.get(i + 1);
                }
                previousPoint = path.get(i);
            }

            if (i == stopIndex) {
                compressedPath.add(path.get(i));
            }
        }

        return compressedPath;
    }

    private static double getHeading(LngLatAlt from, LngLatAlt to) {
        double longitude1 = Math.toRadians(from.getLongitude());
        double latitude1 = Math.toRadians(from.getLatitude());
        double longitude2 = Math.toRadians(to.getLongitude());
        double latitude2 = Math.toRadians(to.getLatitude());
        double reducedLatitude1 = Math.atan((1 - WGS84_FLATTENING) * Math.tan(latitude1));
        double reducedLatitude2 = Math.atan((1 - WGS84_FLATTENING) * Math.tan(latitude2));
        double longitudeDifference = longitude2 - longitude1;
        double lambda = longitudeDifference;
        double sinSigma = 0;
        double cosSigma = 0;
        double sigma = 0;
        double sinAlpha = 0;
        double cosSquaredAlpha = 0;
        double cosDoubleSigmaMidpoint = 0;

        for (int iteration = 0; iteration < 100; iteration++) {
            double sinLambda = Math.sin(lambda);
            double cosLambda = Math.cos(lambda);
            double firstTerm = Math.cos(reducedLatitude2) * sinLambda;
            double secondTerm = Math.cos(reducedLatitude1) * Math.sin(reducedLatitude2)
                    - Math.sin(reducedLatitude1) * Math.cos(reducedLatitude2) * cosLambda;
            sinSigma = Math.sqrt(firstTerm * firstTerm + secondTerm * secondTerm);
            if (sinSigma == 0) {
                return 180;
            }

            cosSigma = Math.sin(reducedLatitude1) * Math.sin(reducedLatitude2)
                    + Math.cos(reducedLatitude1) * Math.cos(reducedLatitude2) * cosLambda;
            sigma = Math.atan2(sinSigma, cosSigma);
            sinAlpha = Math.cos(reducedLatitude1) * Math.cos(reducedLatitude2) * sinLambda / sinSigma;
            cosSquaredAlpha = 1 - sinAlpha * sinAlpha;
            cosDoubleSigmaMidpoint = cosSquaredAlpha == 0 ? 0
                    : cosSigma - 2 * Math.sin(reducedLatitude1) * Math.sin(reducedLatitude2) / cosSquaredAlpha;

            double coefficient = WGS84_FLATTENING / 16 * cosSquaredAlpha
                    * (4 + WGS84_FLATTENING * (4 - 3 * cosSquaredAlpha));
            double nextLambda = longitudeDifference + (1 - coefficient) * WGS84_FLATTENING * sinAlpha
                    * (sigma + coefficient * sinSigma * (cosDoubleSigmaMidpoint
                            + coefficient * cosSigma * (-1 + 2 * cosDoubleSigmaMidpoint * cosDoubleSigmaMidpoint)));
            if (Math.abs(nextLambda - lambda) <= 1e-12) {
                lambda = nextLambda;
                break;
            }
            lambda = nextLambda;
            if (iteration == 99) {
                return getSphericalHeading(latitude1, latitude2, longitudeDifference);
            }
        }

        double y = Math.cos(reducedLatitude2) * Math.sin(lambda);
        double x = Math.cos(reducedLatitude1) * Math.sin(reducedLatitude2)
                - Math.sin(reducedLatitude1) * Math.cos(reducedLatitude2) * Math.cos(lambda);
        return (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
    }

    private static double getSphericalHeading(double latitude1, double latitude2, double longitudeDifference) {
        double y = Math.sin(longitudeDifference) * Math.cos(latitude2);
        double x = Math.cos(latitude1) * Math.sin(latitude2)
                - Math.sin(latitude1) * Math.cos(latitude2) * Math.cos(longitudeDifference);
        return (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
    }
}
