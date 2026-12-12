
package model;

public class Cancellation {

    private int cancellationId;
    private int bookingId;
    private String ticketNumber;
    private String customerName;
    private String phone;
    private String seatNumbers;
    private String cancellationReason;
    private String cancelledBy;
    private String cancelledAt;

    public Cancellation(
            int cancellationId,
            int bookingId,
            String ticketNumber,
            String customerName,
            String phone,
            String seatNumbers,
            String cancellationReason,
            String cancelledBy,
            String cancelledAt
    ) {
        this.cancellationId = cancellationId;
        this.bookingId = bookingId;
        this.ticketNumber = ticketNumber;
        this.customerName = customerName;
        this.phone = phone;
        this.seatNumbers = seatNumbers;
        this.cancellationReason = cancellationReason;
        this.cancelledBy = cancelledBy;
        this.cancelledAt = cancelledAt;
    }

    public int getCancellationId() {
        return cancellationId;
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

    public String getSeatNumbers() {
        return seatNumbers;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public String getCancelledBy() {
        return cancelledBy;
    }

    public String getCancelledAt() {
        return cancelledAt;
    }
}
