package trustAndSafety.shared.infrastructure.adapter;

import java.time.Instant;

import shared.domain.ports.Clock;

public class FakeClock implements Clock {
    private final Instant now;

    public FakeClock(Instant now){
        this.now = now;
    }

    @Override
    public Instant now(){
        return now;
    }
}
