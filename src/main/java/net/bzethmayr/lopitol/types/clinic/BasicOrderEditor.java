package net.bzethmayr.lopitol.types.clinic;

import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.time.Instant;
import java.util.NavigableMap;

public class BasicOrderEditor<O> implements OrderEditor<O> {

    private final TypeToken<OrderEditor<O>> typeToken;

    public BasicOrderEditor(final TypeToken<OrderEditor<O>> typeToken, final NavigableMap<Instant, O> orders) {
        this.typeToken = typeToken;
    }

    @Override
    public TypeToken<OrderEditor<O>> getTypeToken() {
        return typeToken;
    }
}
