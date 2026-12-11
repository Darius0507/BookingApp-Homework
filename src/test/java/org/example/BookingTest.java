package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

class BookingTest {
    private Connection connection;
    private Booking booking;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/booking_app", "postgres", "postgres"
        );
        booking = new Booking(connection);
        try (PreparedStatement preparedStatement = connection.prepareStatement("TRUNCATE TABLE  accommodation_room_fair_relation,accommodation,room_fair RESTART IDENTITY")) {
            preparedStatement.executeUpdate();
        }
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void insertPrintPriceTest() throws SQLException {
        //given
        String type1 = "Double";
        String bed1 = "King";
        int guests = 2;
        String description1 = "Room with extra bed";
        double price1 = 150.00;
        String season1 = "Summer";

        String type2 = "Double";
        String bed2 = "King";
        int guests2 = 2;
        String description2 = "Standard room";
        double price2 = 90.00;
        String season2 = "Winter";

        //when
        booking.roomWithPrice(type1, bed1, guests, description1, price1, season1);
        booking.roomWithPrice(type2, bed2, guests2, description2, price2, season2);
        booking.printRoomPrice();

        //then
        String countQuery = "SELECT COUNT(*) FROM accommodation_room_fair_relation";
        try (PreparedStatement preparedStatement = connection.prepareStatement(countQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            resultSet.next();
            int total = resultSet.getInt(1);
            assertEquals(2, total);
        }
    }

}