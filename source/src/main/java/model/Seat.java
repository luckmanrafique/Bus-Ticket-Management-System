
package model;

public class Seat {

    private int seatId;
    private int busId;
    private String seatNumber;
    private boolean booked;

    public Seat(int seatId, int busId, String seatNumber, boolean booked) {
        this.seatId = seatId;
        this.busId = busId;
        this.seatNumber = seatNumber;
        this.booked = booked;
    }

    public int getSeatId() {
        return seatId;
    }

    public int getBusId() {
        return busId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}
