/**
 * Extension interfaces and base classes for adaptability capabilities.
 * <p>
 * This package provides a hierarchy of extension interfaces that can be implemented
 * by adaptable types to enhance their adaptation capabilities. The interfaces are
 * organized in a logical hierarchy from basic to more specialized functionality:
 * <ul>
 * <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.extension.SelfRegisteringAdaptable} - 
 *     For adaptables that know their own adaptations and can register them</li>
 * <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable} - 
 *     For adaptables that can register adaptations dynamically at runtime</li>
 * <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.extension.StaticallyRegisteringAdaptable} - 
 *     For adaptables that register adaptations during static initialization</li>
 * <li>{@link net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder} - 
 *     For handling argument rebinding and validation during adaptation</li>
 * </ul>
 * <p>
 * The package also includes base classes and utility implementations that provide
 * concrete functionality for implementing these extension interfaces, including
 * registry implementations and adaptation utilities.
 */
package net.bzethmayr.lopitol.capabilities.adaptability.extension;