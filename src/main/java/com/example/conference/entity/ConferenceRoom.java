
package com.example.conference.entity;
import jakarta.persistence.*;

@Entity
public class ConferenceRoom {

 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 private String name;
 private int capacity;

 @Version
 private Long version;


 public ConferenceRoom(Long id, String name, int capacity) {
  this.id = id;
  this.name = name;
  this.capacity = capacity;
 }

 public ConferenceRoom() {

 }


 public Long getId() {
  return id;
 }

 public void setId(Long id) {
  this.id = id;
 }

 public String getName() {
  return name;
 }

 public void setName(String name) {
  this.name = name;
 }

 public int getCapacity() {
  return capacity;
 }

 public void setCapacity(int capacity) {
  this.capacity = capacity;
 }
}
