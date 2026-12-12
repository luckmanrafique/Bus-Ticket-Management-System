
package model;

public class Trip {

    private int tripId;
    private int busId;
    private int routeId;
    private String busNumber;
    private String source;
    private String destination;
    private String journeyDate;
    private String departureTime;
    private String status;

    public Trip(int tripId, int busId, int routeId,
                String busNumber, String source, String destination,
                String journeyDate, String departureTime, String status) {

        this.tripId = tripId;
        this.busId = busId;
        this.routeId = routeId;
        this.busNumber = busNumber;
        this.source = source;
        this.destination = destination;
        this.journeyDate = journeyDate;
        this.departureTime = departureTime;
        this.status = status;
    }

    public int getTripId() {
        return tripId;
    }

    public int getBusId() {
        return busId;
    }

    public int getRouteId() {
        return routeId;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public String getJourneyDate() {
        return journeyDate;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public String getStatus() {
        return status;
    }
}
