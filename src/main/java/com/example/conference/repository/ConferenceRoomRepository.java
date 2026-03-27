
package com.example.conference.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.conference.entity.ConferenceRoom;
import java.util.*;

public interface ConferenceRoomRepository extends JpaRepository<ConferenceRoom,Long>{
 List<ConferenceRoom> findAllByOrderByCapacityAsc();
}
