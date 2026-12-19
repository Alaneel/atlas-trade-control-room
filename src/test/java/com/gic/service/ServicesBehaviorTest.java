package com.gic.service;

import com.gic.model.*;
import com.gic.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicesBehaviorTest {
    @Mock LimitRepository limits;
    @Mock InstrumentRepository instruments;
    @Mock ApprovalRequestRepository approvals;
    @InjectMocks LimitService limitService;
    @InjectMocks InstrumentService instrumentService;
    @InjectMocks ApprovalService approvalService;

    @Test void reservationAndReleaseUpdateTheStoredLimit() {
        Limit limit = new Limit(); limit.setCounterparty("bank"); limit.setInstrumentGroup("bond"); limit.setAvailableLimit(100.0);
        when(limits.findByCounterpartyAndInstrumentGroup("bank", "bond")).thenReturn(Collections.singletonList(limit));
        assertTrue(limitService.checkAndReserveLimit("bank", "bond", 40.0));
        assertEquals(60.0, limit.getAvailableLimit());
        assertFalse(limitService.checkAndReserveLimit("bank", "bond", 61.0));
        limitService.releaseLimitReservation("bank", "bond", 40.0);
        assertEquals(100.0, limit.getAvailableLimit());
        verify(limits, times(2)).save(limit);
    }
    @Test void absentLimitCannotBeReserved() {
        when(limits.findByCounterpartyAndInstrumentGroup("missing", "bond")).thenReturn(Collections.emptyList());
        assertNull(limitService.getAvailableLimit("missing", "bond"));
        assertFalse(limitService.checkAndReserveLimit("missing", "bond", 1.0));
        verify(limits, never()).save(any());
    }
    @Test void instrumentLookupDistinguishesMissingAndFound() {
        Instrument instrument = new Instrument(); instrument.setId("i1"); instrument.setInstrumentGroup("bond");
        when(instruments.findById("i1")).thenReturn(Optional.of(instrument));
        when(instruments.findById("none")).thenReturn(Optional.empty());
        assertTrue(instrumentService.verifyInstrument("i1").isValid());
        assertSame(instrument, instrumentService.verifyInstrument("i1").getInstrument());
        assertFalse(instrumentService.verifyInstrument("none").isValid());
    }
    @Test void newApprovalIsPendingAndRetainsRequest() {
        InstrumentVerificationRequest request = new InstrumentVerificationRequest(); request.setInstrument("bond");
        when(approvals.save(any())).thenAnswer(call -> call.getArgument(0));
        ApprovalRequest result = approvalService.createApprovalRequest(request);
        assertEquals("PENDING", result.getStatus()); assertSame(request, result.getInstrumentVerificationRequest());
    }
    @Test void circuitBreakerFallsBackWhenOperationFails() {
        RedisCircuitBreakerService service = new RedisCircuitBreakerService();
        assertEquals("fallback", service.executeWithCircuitBreaker("key", () -> { throw new IllegalStateException(); }, () -> "fallback"));
        assertEquals("value", service.executeWithCircuitBreaker("key", () -> "value", () -> "fallback"));
    }
}
