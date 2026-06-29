package shared.infrastructure.adapter;

import shared.domain.ports.IdGenerator;

public class FakeIdGenerator implements IdGenerator {
    
    private String id;

    public FakeIdGenerator() {
        this("id-1");
    }

    public FakeIdGenerator(String id) {
        this.id = id;
    }

    @Override
    public String generate(){
        return id;
    }
}
