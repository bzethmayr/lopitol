/**
 * Capabilities and bolt-ons supporting
 * {@link net.bzethmayr.lopitol.capabilities.adaptability.Adaptable#adaptTo(net.bzethmayr.lopitol.types.meta.TypeToken, java.lang.Object...) Adaptable.adaptTo}
 * and
 * {@link net.bzethmayr.lopitol.capabilities.adaptability.Adaptable#adaptTo(java.lang.Class, java.lang.Object...) related}.
 * Full credit to Apache Sling for the notion<!-- for raw types without arguments using a tightly bound registry-->.
 * This implementation differs in supporting source and target type parameterization.
 */
@StealMe
package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.declarations.StealMe;
/*
 * This is headed for somewhere in fungu.
 * Since some architects will be violently allergic to it,
 * it may not end up in the core library.
 */
