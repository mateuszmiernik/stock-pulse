package pl.stockpulse.status;

import org.springframework.stereotype.Service;

@Service
public class StatusService {
    public StatusResponse getStatus() {
        return new StatusResponse("Stock Pulse", "UP");
    }
}
