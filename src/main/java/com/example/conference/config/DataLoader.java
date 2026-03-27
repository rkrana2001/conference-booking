
package com.example.conference.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.example.conference.entity.*;
import com.example.conference.repository.*;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner load(ConferenceRoomRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new ConferenceRoom(null,"Amaze",3));
                repo.save(new ConferenceRoom(null,"Beauty",7));
                repo.save(new ConferenceRoom(null,"Inspire",12));
                repo.save(new ConferenceRoom(null,"Strive",20));
            }
        };
    }
}
