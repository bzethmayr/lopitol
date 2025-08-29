/**
 * Adapter registries.
 * These provide a means of decoupling adaptations from any particular adaptable class.
 * Concrete classes here are generally final, as they are designed for composition.
 * For example, a robust system for an application framework might consist of
 * a resolving registry over a delegating registry over one or more rebinding registries over one or more mapping registries.
 * <table>
 *     <th><tr><td>class</td><td>use cases</td><td>...</td></tr></th>
 *     <tr>
 *         <td>{@link net.bzethmayr.lopitol.capabilities.adaptability.registry.ConcurrentAdapterRegistry ConcurrentAdapterRegistry}</td>
 *         <td>directly mapping (invariant) map-based registry safe for use by multiple threads</td>
 *         <td>provides listing capabilities, which wrapping registries may delegate to</td>
 *     </tr>
 *     <tr>
 *         <td>{@link net.bzethmayr.lopitol.capabilities.adaptability.registry.RebindingAdapterRegistry RebindingAdapterRegistry}</td>
 *         <td>applies a common set of checks and/or argument resolutions to adaptations</td>
 *         <td>not strictly required for rebinding as rebinding adaptations can be registered a-la-carte into any registry</td>
 *     </tr>
 *     <tr>
 *         <td>{@link net.bzethmayr.lopitol.capabilities.adaptability.registry.DelegatingAdapterRegistry DelegatingAdapterRegistry}</td>
 *         <td>looks up adaptations across multiple heterogeneous registries - excluding a "primary" registry makes this a read-only surface</td>
 *         <td>aggregates any listing capabilities of wrapped registries</td>
 *     </tr>
 * </table>
 */
package net.bzethmayr.lopitol.capabilities.adaptability.registry;