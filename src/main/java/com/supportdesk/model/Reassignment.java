package com.supportdesk.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity
public class Reassignment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne private Ticket ticket;
 @ManyToOne private AppUser fromAgent;
 @ManyToOne private AppUser toAgent;
 private Instant changedAt=Instant.now();
 protected Reassignment(){}
 public Reassignment(Ticket t,AppUser f,AppUser to){ticket=t;fromAgent=f;toAgent=to;}
}