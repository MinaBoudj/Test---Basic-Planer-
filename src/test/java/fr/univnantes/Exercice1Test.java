package fr.univnantes;

import fr.univnantes.basicplanner.PlannerException;
import fr.univnantes.basicplanner.impl.BasicPlannerImpl;
import fr.univnantes.basicplanner.impl.MeetingImpl;
import fr.univnantes.basicplanner.impl.SystemClock;
import fr.univnantes.util.TimeManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Exercice1Test {

    Instant instant1;
    Instant instant2;
    Instant instant3;
    Instant instant4;
    Instant instant5;
    Instant instant6;
    Instant instant7;

    @BeforeEach
    public void setUp() {
        instant1 = TimeManagement.createInstant("2024-03-11 11:00", ZoneId.systemDefault());
        instant2 = TimeManagement.createInstant("2024-03-11 15:00", ZoneId.systemDefault());
        instant3 = TimeManagement.createInstant("2024-03-11 10:00", ZoneId.systemDefault());
        instant4 = TimeManagement.createInstant("2024-03-11 12:00", ZoneId.systemDefault());
        instant5 = TimeManagement.createInstant("2024-03-11 16:00", ZoneId.systemDefault());
        instant6 = TimeManagement.createInstant("2024-03-11 17:00", ZoneId.systemDefault());
        instant7 = TimeManagement.createInstant("2024-03-11 13:00", ZoneId.systemDefault());
    }

    @Nested
    @DisplayName("Test class MeetingImpl")
    class MeetingImplTest{

        @Test
        @DisplayName("Construct a meeting with title empty")
        void testConstruct() {
            //when
            MeetingImpl meeting = new MeetingImpl(instant1, instant2, "");

            //then
            assertEquals(meeting.getStartTime(), instant1);
            assertEquals(meeting.getEndTime(), instant2);
            assertEquals(meeting.getTitle(), "");
        }

        @Nested
        @DisplayName("Test Method setReminder")
        class setReminderTest{

            @Test
            @DisplayName("Existing Reminder, set reminder with time null")
            void testSetReminderWithExistingReminderTurnToNull(){
                //Given
                MeetingImpl meeting = new MeetingImpl(instant1, instant2, "Meeting1");
                Duration duration = Duration.ofHours(3);
                meeting.setReminder(duration);

                //When
                meeting.setReminder(null);

                //oracle
                assertEquals(meeting.getReminderDuration(), duration);
            }

            @Test
            @DisplayName("set reminder to null, without existing meeting")
            void testSetReminderToNullNoMeetingExisting(){
                //given
                MeetingImpl meeting = new MeetingImpl(instant1, instant2, "Meeting1");

                //when
                meeting.setReminder(null);

                //oracle
                assertNull(meeting.getReminderDuration());
            }

            @Test
            @DisplayName("Existing Reminder, set reminder with duration inf to 5")
            void testSetExistingReminderWithDurationInfTo5(){
                //Given
                MeetingImpl meeting = new MeetingImpl(instant1, instant2, "Meeting1");
                Duration duration = Duration.ofHours(3);
                meeting.setReminder(duration);

                //When + oracle
                assertThrows(Exception.class, () -> meeting.setReminder(Duration.ofMinutes(4)));
            }

            @Test
            @DisplayName("Existing Reminder, set reminder with duration 15 min")
            void testSetExistingReminderWithDuration(){
                //Given
                MeetingImpl meeting = new MeetingImpl(instant1, instant2, "Meeting1");
                Duration duration = Duration.ofMinutes(15);
                meeting.setReminder(duration);

                //When
                meeting.setReminder(duration);

                //oracle
                assertEquals(meeting.getReminderDuration(), duration);
            }

        }
    }

    @Nested
    @DisplayName("Test class BasicPlannerImpl")
    class BasicPlannerImplTest {

        BasicPlannerImpl basicPlanner = new BasicPlannerImpl(new SystemClock());
        MeetingImpl meeting;

        @BeforeEach
        public void setUp() throws PlannerException {
            meeting = new MeetingImpl(instant1, instant2, "Meeting1");
            basicPlanner.addMeeting(meeting);
        }

        @Nested
        @DisplayName("Test Method addMeeting")
        class addMeetingTest {

            @Test
            @DisplayName("meeting end when other meeting is ..")
            void testAddMeetingWithExistingEndTime() throws PlannerException {

                MeetingImpl meeting1 = new MeetingImpl(instant3, instant4, "Meeting2");

                //when + oracle
                assertThrows(Exception.class, ()-> basicPlanner.addMeeting(meeting1));
            }

            @Test
            @DisplayName("start time meeting overlaps other meeting")
            void testAddMeetingStartTimeOverlaps(){

                MeetingImpl meeting1 = new MeetingImpl(instant4, instant5, "Meeting2");

                //when + oracle
                assertThrows(Exception.class, ()-> basicPlanner.addMeeting(meeting1));
            }

            @Test
            @DisplayName("meeting added with sucess")
            void testAddMeetingSuccefuly() throws PlannerException {
                MeetingImpl meeting1 = new MeetingImpl(instant5, instant6, "Meeting6");

                basicPlanner.addMeeting(meeting1);

                assertIterableEquals(List.of(meeting, meeting1), basicPlanner.getAllMeetings());

            }
        }

        @Nested
        @DisplayName("Test moveMeeting method")
        class moveMeetingTest {

            @Test
            @DisplayName("test to move a null meeting")
            void testMoveNullMeeting() {
                assertThrows(IllegalArgumentException.class, () -> basicPlanner.moveMeeting(null, instant1));
            }

            @Test
            @DisplayName("test to move an Existing meeting")
            void testToMoveExistingMeeting() {
                MeetingImpl meeting1 = new MeetingImpl(instant3, instant4, "M2");

                assertThrows(PlannerException.class, () -> basicPlanner.moveMeeting(meeting1, instant1));
            }

            @Test
            @DisplayName("test to move a meeting to other hour overlap an other one")
            void testToMoveMeetingOverlapOtherOne() throws PlannerException {
                MeetingImpl meeting1 = new MeetingImpl(instant5, instant6, "M3");
                basicPlanner.addMeeting(meeting1);

                assertThrows(PlannerException.class, ()-> basicPlanner.moveMeeting(meeting1, instant1));
            }

            @Test
            @DisplayName("test to move end time of the meeting to other hour overlap an other one")
            void testToMoveEndTimeMeetingOverlapOtherOne() throws PlannerException {
                MeetingImpl meeting1 = new MeetingImpl(instant5, instant6, "M3");
                basicPlanner.addMeeting(meeting1);

                assertThrows(PlannerException.class, ()-> basicPlanner.moveMeeting(meeting1, instant7));
            }
        }
    }
}
