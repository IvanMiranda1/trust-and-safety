package shared.infrastructure.adapter;

import java.time.Instant;

import shared.domain.ports.Clock;

public class SystemClock implements Clock {

    @Override
    public Instant now() {
        return Instant.now();
    }

}
