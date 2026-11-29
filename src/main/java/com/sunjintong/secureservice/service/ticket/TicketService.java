package com.sunjintong.secureservice.service.ticket;

import com.sunjintong.secureservice.common.BizException;
import com.sunjintong.secureservice.common.ErrorCode;
import com.sunjintong.secureservice.entity.ticket.Ticket;
import com.sunjintong.secureservice.repository.TicketRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TicketService {
    private static final int PAGE_SIZE = 5;
    private final TicketRepository tickets;

    public TicketService(TicketRepository tickets) {
        this.tickets = tickets;
    }
//从认证身份获取用户 ID，并执行幂等提交
    public Ticket submit(Long reporterId, UUID requestId, String draft) {
        String key = requestId.toString();
        return tickets.findByReporterIdAndRequestId(reporterId, key)
                .orElseGet(() -> createTicket(reporterId, key, draft));
    }

    public List<Ticket> listRecentTickets(Long reporterId) {
        return tickets.findTop5ByReporterIdOrderByCreatedAtDescIdDesc(reporterId);
    }
//只查询当前用户ID对应的工单
    public Slice<Ticket> listTicketPage(Long reporterId, int page) {
        PageRequest pageRequest = PageRequest.of(page - 1, PAGE_SIZE);
        if (pageRequest.getOffset() > Integer.MAX_VALUE) {
            throw new BizException(ErrorCode.PARAM_INVALID, "page is out of range");
        }
        return tickets.findByReporterIdOrderByCreatedAtDescIdDesc(reporterId, pageRequest);
    }

    private Ticket createTicket(Long reporterId, String requestId, String draft) {
        try {
            return tickets.saveAndFlush(new Ticket(reporterId, requestId, draft));
        } catch (DataIntegrityViolationException exception) {
            return tickets.findByReporterIdAndRequestId(reporterId, requestId)
                    .orElseThrow(() -> exception);
        }
    }
}
