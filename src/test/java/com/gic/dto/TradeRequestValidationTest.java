package com.gic.dto;
import com.gic.model.InstrumentVerificationRequest;
import org.junit.jupiter.api.Test;
import javax.validation.Validation;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class TradeRequestValidationTest {
    @Test void rejectsMissingAndInvalidFields() {
        var validator = Validation.buildDefaultValidatorFactory().getValidator();
        var bad = new TradeRequestDTO(null, "", BigDecimal.ZERO);
        assertEquals(4, validator.validate(bad).size());
        var empty = new TradeRequestDTO(); empty.setInstrumentVerificationRequest(new InstrumentVerificationRequest());
        assertNotNull(empty.getInstrumentVerificationRequest());
        var good = new TradeRequestDTO(new InstrumentVerificationRequest(), "bank", new BigDecimal("100.00"));
        assertTrue(validator.validate(good).isEmpty());
        good.setCounterparty("other"); good.setAmount(new BigDecimal("10.00"));
        assertEquals("other", good.getCounterparty()); assertEquals(new BigDecimal("10.00"), good.getAmount());
    }
}
