package com.yorku.parking.service;

import com.yorku.parking.utils.BookingUtil;
import com.yorku.parking.utils.CSVHandler;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Covers booking, checkout, navigation and account rules against the real data format. */
class BookingFlowTest {
    private static final Path DATA = Path.of("src/main/resources");
    private static final Path USERS = DATA.resolve("users.csv");
    private static final Path SPACES = DATA.resolve("parking_spaces.csv");
    private static final Path BOOKINGS = DATA.resolve("bookings.csv");

    private byte[] users, spaces, bookings;

    @BeforeEach
    void setUp() throws IOException {
        users = Files.readAllBytes(USERS);
        spaces = Files.readAllBytes(SPACES);
        bookings = Files.readAllBytes(BOOKINGS);
        Files.writeString(USERS, "sam,pw1,student,enabled\nmia,pw2,manager,enabled\nroot,pw3,supermanager,enabled");
        Files.writeString(SPACES, "lot,space,status\nPS001,A1,Available\nPS001,A2,Disabled\nPS002,A1,Available\n");
        Files.writeString(BOOKINGS, "BookingID,Username,Plate,Space,Hours\n");
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.write(USERS, users);
        Files.write(SPACES, spaces);
        Files.write(BOOKINGS, bookings);
    }

    private String status(String spaceId) {
        return new ParkingService().findSpace(spaceId)[2];
    }

    @Test
    void aSpaceCanOnlyBeReservedOnce() throws IOException {
        assertTrue(BookingUtil.setSpaceStatus("PS001-A1", "Available", "Occupied"));
        assertFalse(BookingUtil.setSpaceStatus("PS001-A1", "Available", "Occupied"));
        assertEquals("Occupied", status("PS001-A1"));
        assertEquals("Available", status("PS002-A1"), "the same space number in another lot must not change");
    }

    @Test
    void aDisabledSpaceCannotBeReserved() throws IOException {
        assertFalse(BookingUtil.setSpaceStatus("PS001-A2", "Available", "Occupied"));
        assertEquals("Disabled", status("PS001-A2"));
    }

    @Test
    void cancellingAndCheckingOutBothFreeTheSpace() throws IOException {
        BookingService service = new BookingService();
        for (boolean checkout : new boolean[]{false, true}) {
            BookingUtil.setSpaceStatus("PS001-A1", "Available", "Occupied");
            BookingUtil.saveBooking("sam", "ABC123", "PS001-A1", 2);
            String booking = service.getBookingsForUser("sam").get(0);
            assertTrue(checkout ? service.completeBooking(booking) : service.cancelBooking(booking));
            assertTrue(service.getBookingsForUser("sam").isEmpty());
            assertEquals("Available", status("PS001-A1"));
        }
    }

    @Test
    void navigationFindsSpacesByLotAndNumber() {
        assertArrayEquals(new String[]{"PS002", "A1", "Available"}, new ParkingService().findSpace("ps002-a1"));
        assertNull(new ParkingService().findSpace("PS999-Z9"));
    }

    @Test
    void onlyTheMatchingRoleCanLogIn() {
        AuthService auth = new AuthService();
        assertFalse(auth.authenticate("sam", "pw1", "Manager"));
        assertTrue(auth.authenticate("mia", "pw2", "Manager"));
        assertFalse(auth.authenticate("mia", "pw2", "SuperManager"));
        assertTrue(auth.authenticate("root", "pw3", "SuperManager"));
    }

    @Test
    void aNewAccountGetsItsOwnLine() throws IOException {
        // The users file above has no final newline, like the original sample data
        CSVHandler.appendRow(USERS.toString(), "lee,pw4,nonfaculty,enabled");
        assertEquals(List.of("root,pw3,supermanager,enabled", "lee,pw4,nonfaculty,enabled"),
                CSVHandler.readRows(USERS.toString()).subList(2, 4));
        assertTrue(new AuthService().authenticate("lee", "pw4", "NonFaculty"));
        assertTrue(new AuthService().authenticate("root", "pw3", "SuperManager"));
    }
}
