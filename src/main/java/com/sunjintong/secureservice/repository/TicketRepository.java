package com.sunjintong.secureservice.repository;

import com.sunjintong.secureservice.entity.ticket.Ticket;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findTop5ByReporterIdOrderByCreatedAtDescIdDesc(Long reporterId);
//按 reporterId 筛选，再按创建时间和 ID 倒序分页。
    Slice<Ticket> findByReporterIdOrderByCreatedAtDescIdDesc(Long reporterId, Pageable pageable);
//reporterId是用户ID，requestId是工单ID
    Optional<Ticket> findByReporterIdAndRequestId(Long reporterId, String requestId);
}
