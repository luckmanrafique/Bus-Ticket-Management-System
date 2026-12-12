
package model;

public class Booking {

    private int bookingId;
    private String ticketNumber;
    private String customerName;
    private String phone;
    private String busNumber;
    private String source;
    private String destination;
    private String journeyDate;
    private String departureTime;
    private String seatNumbers;
    private int seatCount;
    private double totalAmount;
    private String bookingStatus;
    private String bookedBy;
    private String bookingTime;

    public Booking(
            int bookingId,
            String ticketNumber,
            String customerName,
            String phone,
            String busNumber,
            String source,
            String destination,
            String journeyDate,
            String departureTime,
            String seatNumbers,
            int seatCount,
            double totalAmount,
            String bookingStatus,
            String bookedBy,
            String bookingTime
    ) {
        this.bookingId = bookingId;
        this.ticketNumber = ticketNumber;
        this.customerName = customerName;
        this.phone = phone;
        this.busNumber = busNumber;
        this.source = source;
        this.destination = destination;
        this.journeyDate = journeyDate;
        this.departureTime = departureTime;
        this.seatNumbers = seatNumbers;
        this.seatCount = seatCount;
        this.totalAmount = totalAmount;
        this.bookingStatus = bookingStatus;
        this.bookedBy = bookedBy;
        this.bookingTime = bookingTime;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhone() {
        return phone;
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

    public String getSeatNumbers() {
        return seatNumbers;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public String getBookingTime() {
        return bookingTime;
    }
}
