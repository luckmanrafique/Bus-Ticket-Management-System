package model;

public class Route {

    private int routeId;
    private String source;
    private String destination;
    private double distance;
    private double fare;

    public Route(int routeId, String source, String destination,
                 double distance, double fare) {

        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.distance = distance;
        this.fare = fare;
    }

    public int getRouteId() {
        return routeId;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public double getDistance() {
        return distance;
    }

    public double getFare() {
        return fare;
    }
}
