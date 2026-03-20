/**
 * Capabilities and bolt-ons supporting
 * {@link net.bzethmayr.lopitol.capabilities.adaptability.Adaptable#adaptTo(net.bzethmayr.lopitol.types.meta.TypeToken, java.lang.Object...) Adaptable.adaptTo}
 * and
 * {@link net.bzethmayr.lopitol.capabilities.adaptability.Adaptable#adaptTo(java.lang.Class, java.lang.Object...) related}.
 * Full credit to Apache Sling for the notion<!-- for raw types without arguments using a tightly bound registry-->.
 * This implementation differs in supporting source and target type parameterization and registry customization.
 * Interfaces extending {@link net.bzethmayr.lopitol.capabilities.adaptability.Adaptable Adaptable}
 * provide for ad-hoc through type-parameterized and registered bolt-on usage over an injected registry.
 * Classes extending {@link net.bzethmayr.lopitol.capabilities.adaptability.extension.StaticallyRegisteringAdaptable StaticallyRegisteringAdaptable}
 * provide for usage by subclasses over a built-in registry.
 * <p>
 * The adaptability framework consists of three main components:
 * <ul>
 *   <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.annotation} package - Annotations for defining adaptation capabilities and methods</li>
 *   <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.extension} package - Extension interfaces and base classes for enhancing adaptable types</li>
 *   <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.registry} package - Registry implementations for managing and resolving adaptations</li>
 * </ul>
 */
@StealMe
package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.declarations.StealMe;
/*
 * This is headed for somewhere in fungu.
 * Since some architects will be violently allergic to it,
 * it may not end up in the core library.
 */