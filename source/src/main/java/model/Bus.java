
package model;

public class Bus {

    private int busId;
    private String busName;
    private String busNumber;
    private String busType;
    private int seatCapacity;
    private String status;

    public Bus(int busId, String busName, String busNumber,
               String busType, int seatCapacity, String status) {

        this.busId = busId;
        this.busName = busName;
        this.busNumber = busNumber;
        this.busType = busType;
        this.seatCapacity = seatCapacity;
        this.status = status;
    }

    public int getBusId() {
        return busId;
    }

    public String getBusName() {
        return busName;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public String getBusType() {
        return busType;
    }

    public int getSeatCapacity() {
        return seatCapacity;
    }

    public String getStatus() {
        return status;
    }
}
