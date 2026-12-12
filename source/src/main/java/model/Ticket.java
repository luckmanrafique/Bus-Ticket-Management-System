package model;

public class Ticket {

    private String ticketNumber;
    private String customerName;
    private String phone;
    private String busNumber;
    private String source;
    private String destination;
    private String journeyDate;
    private String departureTime;
    private String seatNumbers;
    private double totalAmount;
    private String bookingStatus;

    public Ticket(
            String ticketNumber,
            String customerName,
            String phone,
            String busNumber,
            String source,
            String destination,
            String journeyDate,
            String departureTime,
            String seatNumbers,
            double totalAmount,
            String bookingStatus
    ) {
        this.ticketNumber = ticketNumber;
        this.customerName = customerName;
        this.phone = phone;
        this.busNumber = busNumber;
        this.source = source;
        this.destination = destination;
        this.journeyDate = journeyDate;
        this.departureTime = departureTime;
        this.seatNumbers = seatNumbers;
        this.totalAmount = totalAmount;
        this.bookingStatus = bookingStatus;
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

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }
}
