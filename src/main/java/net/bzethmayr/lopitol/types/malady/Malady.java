package net.bzethmayr.lopitol.types.malady;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.types.Clade;

public interface Malady<T> extends Adaptable<Clade<Malady<T>>> {
}
