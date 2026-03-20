/**
 * Annotations relating to adaptation.
 * <p>
 * Since calls to marked methods are usually reflective,
 * such methods will not show as used in the IDE just from marking them.
 * This library can do nothing about that.
 * On the plus side, it does not imply that the code has been tested in use.
 * On the minus side, it does not show when or where the code is actually in use.
 * <p>
 * This package provides annotations for defining adaptation capabilities within
 * the lopitol framework. The core annotations include:
 * <ul>
 *   <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.annotation.Adapts} - marks methods that perform adaptations between types</li>
 *   <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.annotation.RegistersAdaptations} - marks methods that register adaptation mappings</li>
 *   <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.annotation.Implementation} - identifies types that serve as implementation bases for adaptable types</li>
 * </ul>
 * <p>
 * The annotations work together with the {@link net.bzethmayr.lopitol.capabilities.adaptability.annotation.AdaptsMethodRegistrar} and
 * {@link net.bzethmayr.lopitol.capabilities.adaptability.annotation.RegistrarRegistrar} classes to enable runtime registration of adaptation
 * methods and to support the dynamic discovery and binding of adaptation capabilities.
 * <p>
 * The framework supports both static and dynamic adapter methods, with static methods
 * taking the source type as their first parameter, while dynamic methods use the
 * declaring class as the source type. The annotations allow for flexible specification
 * of source, target, and parameter types, with mechanisms for inference and type
 * constraint checking to ensure type safety during adaptation operations.
 */
package net.bzethmayr.lopitol.capabilities.adaptability.annotation;