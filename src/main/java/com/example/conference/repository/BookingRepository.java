
package com.example.conference.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.conference.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

 @Query("""
    SELECT b FROM Booking b
    WHERE b.room.id = :roomId
    AND b.bookingDate = :date
    AND (:start < b.endTime AND :end > b.startTime)
    """)
 List<Booking> conflicts(
         @Param("roomId") Long roomId,
         @Param("date") LocalDate date,
         @Param("start") LocalTime start,
         @Param("end") LocalTime end
 );
}