package net.bzethmayr.lopitol.types.clinic;

import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterizedAdaptable;
import net.bzethmayr.lopitol.declarations.Citation;

@Citation("45 CFR 170.315(a)(1-3)")
public interface Order<O> extends ParameterizedAdaptable<O, Order<O>> {
}
