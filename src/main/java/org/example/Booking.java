package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Booking {
    private final Connection connection;

    public Booking(Connection connection) {
        this.connection = connection;
    }

    public void roomWithPrice(String type, String bed, int guestNr, String description, double price, String season) throws SQLException {
        String insertAccommodation = "INSERT INTO accommodation (type, bed_type, max_guests, description) VALUES (?, ?, ?, ?)";
        String insertFair = "INSERT INTO room_fair (value,season) VALUES (?, ?)";
        String insertRelation = "INSERT INTO accommodation_room_fair_relation(accommodation_id, room_Fair_Id) VALUES (?, ?)";

        int accommodationId = -1;
        int roomFairId = -1;

        try (PreparedStatement psAcc = connection.prepareStatement(insertAccommodation, new String[]{"id"})) {
            psAcc.setString(1, type);
            psAcc.setString(2, bed);
            psAcc.setInt(3, guestNr);
            psAcc.setString(4, description);
            psAcc.executeUpdate();

            try (ResultSet resultSet = psAcc.getGeneratedKeys()) {
                if (resultSet.next()) {
                    accommodationId = resultSet.getInt(1);
                }
            }
        }
        try (PreparedStatement psFair = connection.prepareStatement(insertFair, new String[]{"id"})) {
            psFair.setDouble(1, price);
            psFair.setString(2, season);
            psFair.executeUpdate();

            try (ResultSet resultSet = psFair.getGeneratedKeys()) {
                if (resultSet.next()) {
                    roomFairId = resultSet.getInt(1);
                }
            }
        }

        if (accommodationId != -1 && roomFairId != -1) {
            try (PreparedStatement psRel = connection.prepareStatement(insertRelation)) {
                psRel.setInt(1, accommodationId);
                psRel.setInt(2, roomFairId);
                psRel.executeUpdate();
            }
        }
    }

    public void printRoomPrice() throws SQLException {
        String query = "SELECT a.id, a.type,a.bed_type, a.max_guests, rf.value, rf.season " +
                " FROM accommodation a " +
                "JOIN accommodation_room_fair_relation rel ON a.id=rel.accommodation_Id " +
                "JOIN room_fair rf ON rel.room_fair_id=rf.id";

        try (PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.printf("Room #%d | Typ:%s | Bed: %s | NrOfGuest: %d | Price: %.2f | Season: %s%n",
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("bed_type"),
                        rs.getInt("max_guests"),
                        rs.getDouble("value"),
                        rs.getString("season")
                );

            }
        }
    }

}
