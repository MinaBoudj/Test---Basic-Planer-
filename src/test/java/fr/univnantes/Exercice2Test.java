package fr.univnantes;

import fr.univnantes.basicplanner.Clock;
import fr.univnantes.basicplanner.PlannerException;
import fr.univnantes.basicplanner.impl.BasicPlannerImpl;
import fr.univnantes.basicplanner.impl.MeetingImpl;
import fr.univnantes.util.TimeManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

public class Exercice2Test {

    static BasicPlannerImpl basicPlanner;
    static Instant instant_debut;
    static Instant instant_fin;
    static MeetingImpl meeting;

    @BeforeEach
    public void setUp() {
        instant_debut = TimeManagement.createInstant("2024-03-11 11:00", ZoneId.systemDefault());
        instant_fin = TimeManagement.createInstant("2024-03-11 12:00", ZoneId.systemDefault());
        meeting = new MeetingImpl(instant_debut, instant_fin, "M1");

    }

    @Nested
    @DisplayName("test seeCurrentMeeting method")
    class seeCurrentMeetingTest{

        @Test
        @DisplayName("No current meeting")
        void testNoCurrentMeeting() throws PlannerException {
            //prepartion du mock
            Clock clock = mock(Clock.class);
            Instant instant1 = TimeManagement.createInstant("2024-03-11 13:00", ZoneId.systemDefault());
            when(clock.getCurrentTime()).thenReturn(instant1);

            basicPlanner = new BasicPlannerImpl(clock);
            basicPlanner.addMeeting(meeting);
            assertNull(basicPlanner.seeCurrentMeeting());
        }

        @Test
        @DisplayName("With current meeting")
        void testExistingCurrentMeeting() throws PlannerException {
            //prepartion du mock
            Clock clock = mock(Clock.class);
            Instant instant1 = TimeManagement.createInstant("2024-03-11 11:30", ZoneId.systemDefault());
            when(clock.getCurrentTime()).thenReturn(instant1);

            basicPlanner = new BasicPlannerImpl(clock);
            basicPlanner.addMeeting(meeting);
            assertEquals(basicPlanner.seeCurrentMeeting(), meeting);
        }

    }

    @Nested
    @DisplayName("test seeActiveReminders method")
    class seeActiveRemindersTest{

        @Test
        @DisplayName("Obtain a meeting")
        void testObtainMeeting() throws PlannerException {
            //prepartion du mock
            Clock clock = mock(Clock.class);
            Instant instant1 = TimeManagement.createInstant("2024-03-11 10:30", ZoneId.systemDefault());
            when(clock.getCurrentTime()).thenReturn(instant1);

            basicPlanner = new BasicPlannerImpl(clock);
            meeting.setReminder(Duration.ofHours(1));
            basicPlanner.addMeeting(meeting);
            assertEquals(basicPlanner.seeActiveReminders(), List.of(meeting));
        }

        @Test
        @DisplayName("Obtain a list empty of meeting")
        void testEmptyMeeting() throws PlannerException {
            //prepartion du mock
            Clock clock = mock(Clock.class);
            Instant instant1 = TimeManagement.createInstant("2024-03-11 10:30", ZoneId.systemDefault());
            when(clock.getCurrentTime()).thenReturn(instant1);

            basicPlanner = new BasicPlannerImpl(clock);
            meeting.setReminder(Duration.ofMinutes(15));
            basicPlanner.addMeeting(meeting);
            assertEquals(basicPlanner.seeActiveReminders(), List.of());
        }
    }
}
