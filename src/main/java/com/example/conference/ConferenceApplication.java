
package com.example.conference;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.example.conference.config.ConferenceProperties;

@SpringBootApplication
@EnableConfigurationProperties(ConferenceProperties.class)
public class ConferenceApplication {
 public static void main(String[] args){
   SpringApplication.run(ConferenceApplication.class,args);
 }
}
