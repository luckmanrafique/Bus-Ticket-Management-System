
package util;

import config.DatabaseConnection;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.text.DecimalFormat;

public class TicketPDFGenerator {

    private static final Color NAVY = new Color(20, 39, 70);
    private static final Color BLUE = new Color(52, 152, 219);
    private static final Color LIGHT = new Color(240, 244, 248);
    private static final Color DARK = new Color(45, 55, 70);

    public File generateTicket(String ticketNumber) throws Exception {

        String sql = """
                SELECT
                    b.ticket_number,
                    b.customer_name,
                    b.phone,
                    b.seat_count,
                    b.total_amount,
                    b.booking_status,
                    bus.bus_name,
                    bus.bus_number,
                    r.source,
                    r.destination,
                    r.distance,
                    t.departure_date,
                    t.departure_time,
                    COALESCE(p.payment_method, 'N/A') AS payment_method,
                    COALESCE(p.payment_status, 'PENDING') AS payment_status,
                    (
                        SELECT GROUP_CONCAT(
                            bs.seat_number
                            ORDER BY bs.seat_number
                            SEPARATOR ', '
                        )
                        FROM booking_seats bs
                        WHERE bs.booking_id = b.booking_id
                    ) AS seat_numbers
                FROM bookings b
                JOIN trips t ON b.trip_id = t.trip_id
                JOIN buses bus ON t.bus_id = bus.bus_id
                JOIN routes r ON t.route_id = r.route_id
                LEFT JOIN payments p ON b.booking_id = p.booking_id
                WHERE b.ticket_number = ?
                ORDER BY p.payment_id DESC
                LIMIT 1
                """;

        String customerName;
        String phone;
        String busName;
        String busNumber;
        String source;
        String destination;
        String distance;
        String journeyDate;
        String departureTime;
        String seatCount;
        String seatNumbers;
        String paymentMethod;
        String paymentStatus;
        String bookingStatus;
        String totalAmount;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, ticketNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "Ticket not found: " + ticketNumber
                    );
                }

                customerName = rs.getString("customer_name");
                phone = rs.getString("phone");
                busName = rs.getString("bus_name");
                busNumber = rs.getString("bus_number");
                source = rs.getString("source");
                destination = rs.getString("destination");
                distance = rs.getString("distance");
                journeyDate = rs.getString("departure_date");
                departureTime = rs.getString("departure_time");
                seatCount = String.valueOf(rs.getInt("seat_count"));
                seatNumbers = rs.getString("seat_numbers");
                paymentMethod = rs.getString("payment_method");
                paymentStatus = rs.getString("payment_status");
                bookingStatus = rs.getString("booking_status");

                DecimalFormat df = new DecimalFormat("0.00");
                totalAmount = df.format(rs.getBigDecimal("total_amount"));
            }
        }

        Path folder = Path.of("generated_tickets").toAbsolutePath();
        Files.createDirectories(folder);

        String safePhone = phone.replaceAll(
                "[^0-9]", ""
        );

        if (safePhone.isEmpty()) {
            throw new Exception("Invalid passenger phone number.");
        }

        File pdfFile = folder.resolve(
                safePhone + ".pdf"
        ).toFile();

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream cs =
                         new PDPageContentStream(document, page)) {

                float width = page.getMediaBox().getWidth();
                float height = page.getMediaBox().getHeight();

                // Header
                cs.setNonStrokingColor(NAVY);
                cs.addRect(0, height - 105, width, 105);
                cs.fill();

                drawText(cs, "BUS TICKET", 30, height - 42,
                        22, PDType1Font.HELVETICA_BOLD, Color.WHITE, 300);

                drawText(cs, "BUS TICKET BOOKING MANAGEMENT SYSTEM",
                        30, height - 65, 8,
                        PDType1Font.HELVETICA, Color.WHITE, 350);

                drawText(cs, "TICKET: " + ticketNumber,
                        30, height - 85, 10,
                        PDType1Font.HELVETICA_BOLD, Color.WHITE, 350);

                float y = height - 135;

                // Passenger section
                drawSection(cs, "PASSENGER INFORMATION", y, width);
                y -= 30;

                drawRow(cs, "Passenger Name", customerName, y);
                y -= 25;

                drawRow(cs, "Phone Number", phone, y);
                y -= 25;

                // Journey section
                drawSection(cs, "JOURNEY INFORMATION", y, width);
                y -= 30;

                drawRow(cs, "Bus Name", busName, y);
                y -= 25;

                drawRow(cs, "Bus Number", busNumber, y);
                y -= 25;

                drawRow(cs, "From", source, y);
                y -= 25;

                drawRow(cs, "Destination", destination, y);
                y -= 25;

                drawRow(cs, "Distance", distance + " km", y);
                y -= 25;

                drawRow(cs, "Journey Date", journeyDate, y);
                y -= 25;

                drawRow(cs, "Departure Time", departureTime, y);
                y -= 25;

                // Seat section
                drawSection(cs, "SEAT INFORMATION", y, width);
                y -= 30;

                drawRow(cs, "Number of Seats", seatCount, y);
                y -= 25;

                drawRow(cs, "Seat Numbers",
                        seatNumbers == null ? "N/A" : seatNumbers, y);
                y -= 35;

                // Payment section
                drawSection(cs, "PAYMENT INFORMATION", y, width);
                y -= 30;

                drawRow(cs, "Payment Method", paymentMethod, y);
                y -= 25;

                drawRow(cs, "Payment Status", paymentStatus, y);
                y -= 25;

                drawRow(cs, "Booking Status", bookingStatus, y);
                y -= 35;

                // Total amount box
                cs.setNonStrokingColor(LIGHT);
                cs.addRect(25, y - 10, width - 50, 38);
                cs.fill();

                drawText(cs, "TOTAL AMOUNT",
                        38, y + 4, 11,
                        PDType1Font.HELVETICA_BOLD, NAVY, 150);

                drawText(cs, "BDT " + totalAmount,
                        width - 145, y + 4, 13,
                        PDType1Font.HELVETICA_BOLD, BLUE, 115);

                // Footer
                drawText(cs, "Thank you for travelling with us!",
                        30, 25, 9,
                        PDType1Font.HELVETICA_BOLD, NAVY, 350);

                drawText(cs, "Please keep this ticket for your journey.",
                        30, 12, 7,
                        PDType1Font.HELVETICA, DARK, 350);
            }

            document.save(pdfFile);
        }

        if (!pdfFile.exists() || pdfFile.length() == 0) {
            throw new Exception("PDF file was not generated correctly.");
        }

        System.out.println("PDF generated successfully!");
        System.out.println("Location: " + pdfFile.getAbsolutePath());
        System.out.println("File size: " + pdfFile.length() + " bytes");

        if (Desktop.isDesktopSupported()
                && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(pdfFile);
        }

        return pdfFile;
    }

    private void drawSection(
            PDPageContentStream cs,
            String title,
            float y,
            float pageWidth
    ) throws Exception {

        cs.setNonStrokingColor(LIGHT);
        cs.addRect(25, y - 7, pageWidth - 50, 21);
        cs.fill();

        drawText(cs, title, 32, y,
                9, PDType1Font.HELVETICA_BOLD, NAVY, 350);
    }

    private void drawRow(
            PDPageContentStream cs,
            String label,
            String value,
            float y
    ) throws Exception {

        drawText(cs, label, 35, y,
                8, PDType1Font.HELVETICA_BOLD, DARK, 115);

        drawText(cs, value == null ? "N/A" : value, 155, y,
                8, PDType1Font.HELVETICA, Color.BLACK, 220);
    }

    private void drawText(
            PDPageContentStream cs,
            String text,
            float x,
            float y,
            float fontSize,
            PDType1Font font,
            Color color,
            float maxWidth
    ) throws Exception {

        if (text == null) {
            text = "";
        }

        // Standard PDF fonts support a limited character set.
        // Replace unsupported characters to prevent PDF generation errors.
        text = text.replaceAll("[^\\x20-\\x7E]", "?");

        while (!text.isEmpty()
                && font.getStringWidth(text) / 1000 * fontSize > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }

        cs.beginText();
        cs.setFont(font, fontSize);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }
}
