package pl.stockpulse.status;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusServiceTest {

    @Test
    void returnsApplicationNameAndStatus() {
        StatusService service = new StatusService();

        StatusResponse result = service.getStatus();

        assertEquals("Stock Pulse", result.application());
        assertEquals("UP", result.status());
    }
}