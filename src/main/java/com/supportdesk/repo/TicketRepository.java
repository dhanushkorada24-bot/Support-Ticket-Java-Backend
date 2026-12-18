package com.supportdesk.repo;
import com.supportdesk.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface TicketRepository extends JpaRepository<Ticket,Long>{
 List<Ticket> findByCustomerIdOrderByCreatedAtDesc(Long id);
 List<Ticket> findByAssignedAgentIdOrderByCreatedAtDesc(Long id);
}