package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Seat numbering: rows of four (A1..A4). A single leftover seat joins the last row (K5). */
public final class SeatLayout {
    private SeatLayout() {}

    public static List<String> seatNumbers(int capacity) {
        List<String> seats = new ArrayList<>();
        int regular = (capacity >= 5 && capacity % 4 == 1) ? capacity - 1 : capacity;
        for (int i = 0; i < regular; i++) {
            seats.add("" + (char) ('A' + i / 4) + (i % 4 + 1));
        }
        if (regular < capacity) {
            seats.add("" + (char) ('A' + (regular - 1) / 4) + 5);
        }
        return seats;
    }

    /** Adds missing seats and removes extra ones that are not booked. */
    public static void sync(Connection con, int busId, int capacity) throws SQLException {
        List<String> seats = seatNumbers(capacity);
        if (seats.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT IGNORE INTO bus_seats (bus_id, seat_number) VALUES (?, ?)")) {
            for (String seat : seats) {
                ps.setInt(1, busId);
                ps.setString(2, seat);
                ps.addBatch();
            }
            ps.executeBatch();
        }
        String marks = String.join(",", Collections.nCopies(seats.size(), "?"));
        String sql = "DELETE FROM bus_seats WHERE bus_id = ? AND seat_number NOT IN (" + marks + ")"
                + " AND seat_number NOT IN (SELECT bs.seat_number FROM booking_seats bs"
                + " JOIN trips t ON t.trip_id = bs.trip_id"
                + " WHERE t.bus_id = ? AND t.departure_date >= CURDATE())";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setInt(i++, busId);
            for (String seat : seats) {
                ps.setString(i++, seat);
            }
            ps.setInt(i, busId);
            ps.executeUpdate();
        }
    }
}
