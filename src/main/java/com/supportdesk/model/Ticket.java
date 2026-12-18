package com.supportdesk.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class Ticket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String subject;
 @Column(nullable=false,length=5000) private String description;
 @Enumerated(EnumType.STRING) private Priority priority=Priority.MEDIUM;
 @Enumerated(EnumType.STRING) private TicketStatus status=TicketStatus.OPEN;
 @ManyToOne(optional=false) private AppUser customer;
 @ManyToOne private AppUser assignedAgent;
 private Instant createdAt=Instant.now();
 private int reassignmentCount=0;
 public Long getId(){return id;} public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public Priority getPriority(){return priority;} public void setPriority(Priority v){priority=v;}
 public TicketStatus getStatus(){return status;} public void setStatus(TicketStatus v){status=v;}
 public AppUser getCustomer(){return customer;} public void setCustomer(AppUser v){customer=v;}
 public AppUser getAssignedAgent(){return assignedAgent;} public void setAssignedAgent(AppUser v){assignedAgent=v;}
 public Instant getCreatedAt(){return createdAt;} public int getReassignmentCount(){return reassignmentCount;}
 public void setReassignmentCount(int v){reassignmentCount=v;}
}