
package com.example.conference.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.conference.entity.ConferenceRoom;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public interface ConferenceRoomRepository extends JpaRepository<ConferenceRoom,Long>{
 @Query("""
SELECT r FROM ConferenceRoom r
WHERE r.capacity >= :people
AND NOT EXISTS (
    SELECT b FROM Booking b
    WHERE b.room.id = r.id
    AND b.bookingDate = :date
    AND (:start < b.endTime AND :end > b.startTime)
)
ORDER BY r.capacity ASC
""")
 Page<ConferenceRoom> findAvailableRooms(
         int people,
         LocalDate date,
         LocalTime start,
         LocalTime end,
         Pageable pageable
 );

 List<ConferenceRoom> findAllByOrderByCapacityAsc();
 List<ConferenceRoom> findByCapacityGreaterThanEqualOrderByCapacityAsc(int people);
}
