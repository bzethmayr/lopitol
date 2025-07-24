package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.types.meta.TypeToken;

public interface Adaptable {

    default <T> T adaptTo(final Class<T> relatedInterface) {
        return null;
    }

    default <T> T adaptTo(final TypeToken<T> relatedInterface) {
        return null;
    }
}
