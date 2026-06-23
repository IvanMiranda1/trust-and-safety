package shared.infrastructure.adapter;

import java.util.UUID;

import shared.domain.ports.IdGenerator;

public final class UuidIdGenerator implements IdGenerator {

    @Override
    public String generate() {
        return UUID.randomUUID().toString();
    }

}
