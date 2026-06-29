package shared.infrastructure.adapter;

import java.time.Instant;

import shared.domain.ports.Clock;

public class FakeClock implements Clock {
    private final Instant now;

    public FakeClock(){
         this(Instant.parse("2026-01-01T00:00:00Z"));
    }
    
    public FakeClock(Instant now){
        this.now = now;
    }

    @Override
    public Instant now(){
        return now;
    }
}
