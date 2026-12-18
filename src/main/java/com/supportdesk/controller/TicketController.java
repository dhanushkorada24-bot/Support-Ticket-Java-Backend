package com.supportdesk.controller;
import com.supportdesk.model.*; import com.supportdesk.repo.*; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api")
public class TicketController {
 private final TicketRepository tickets; private final UserRepository users; private final ReassignmentRepository history;
 public TicketController(TicketRepository t,UserRepository u,ReassignmentRepository h){tickets=t;users=u;history=h;}
 private AppUser current(Authentication a){return users.findByEmail(a.getName()).orElseThrow();}
 private Map<String,Object> view(Ticket t){Map<String,Object> m=new LinkedHashMap<>();m.put("id",t.getId());m.put("subject",t.getSubject());m.put("description",t.getDescription());m.put("priority",t.getPriority());m.put("status",t.getStatus());m.put("createdAt",t.getCreatedAt());m.put("customerId",t.getCustomer().getId());m.put("assignedAgentId",t.getAssignedAgent()==null?null:t.getAssignedAgent().getId());return m;}
 @GetMapping("/tickets") public List<Map<String,Object>> all(Authentication a){AppUser u=current(a);List<Ticket> list=u.getRole()==Role.CUSTOMER?tickets.findByCustomerIdOrderByCreatedAtDesc(u.getId()):u.getRole()==Role.AGENT?tickets.findByAssignedAgentIdOrderByCreatedAtDesc(u.getId()):tickets.findAll();return list.stream().map(this::view).toList();}
 public record CreateTicket(String subject,String description,Priority priority){}
 @PostMapping("/tickets") public ResponseEntity<?> create(@RequestBody CreateTicket r,Authentication a){
  if(r.subject()==null||r.subject().isBlank()||r.description()==null||r.description().isBlank())return ResponseEntity.badRequest().body(Map.of("message","Subject and description are required"));
  Ticket t=new Ticket();t.setSubject(r.subject());t.setDescription(r.description());t.setPriority(r.priority()==null?Priority.MEDIUM:r.priority());t.setCustomer(current(a));return ResponseEntity.ok(view(tickets.save(t)));
 }
 public record UpdateTicket(TicketStatus status,Long assignedAgentId){}
 @PatchMapping("/tickets/{id}") public ResponseEntity<?> update(@PathVariable Long id,@RequestBody UpdateTicket r,Authentication a){
  AppUser actor=current(a);Ticket t=tickets.findById(id).orElse(null);if(t==null)return ResponseEntity.notFound().build();
  if(actor.getRole()==Role.CUSTOMER&&!t.getCustomer().getId().equals(actor.getId()))return ResponseEntity.status(403).build();
  if(actor.getRole()==Role.CUSTOMER)return ResponseEntity.status(403).build();
  if(r.status()!=null)t.setStatus(r.status());
  if(r.assignedAgentId()!=null){if(actor.getRole()!=Role.ADMIN)return ResponseEntity.status(403).body(Map.of("message","Only admin can assign agents"));if(t.getReassignmentCount()>=1)return ResponseEntity.badRequest().body(Map.of("message","Reassignment limit reached"));AppUser next=users.findById(r.assignedAgentId()).orElse(null);if(next==null||next.getRole()!=Role.AGENT)return ResponseEntity.badRequest().body(Map.of("message","Agent not found"));history.save(new Reassignment(t,t.getAssignedAgent(),next));t.setAssignedAgent(next);t.setReassignmentCount(t.getReassignmentCount()+1);}
  return ResponseEntity.ok(view(tickets.save(t)));
 }
 @GetMapping("/agents") public List<Map<String,Object>> agents(Authentication a){if(current(a).getRole()==Role.CUSTOMER)return List.of();return users.findByRole(Role.AGENT).stream().map(u->Map.<String,Object>of("id",u.getId(),"name",u.getName(),"email",u.getEmail())).toList();}
}