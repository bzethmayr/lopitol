package net.bzethmayr.lopitol.types;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.types.demographics.NamesPerson;

public interface Provider extends Adaptable<Provider> {
    NamesPerson providerName();
}
