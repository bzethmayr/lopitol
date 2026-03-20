/**
 * This package provides annotations and utilities for linking code elements to regulatory citations.
 * <p>
 * The main annotation is
 * {@link net.bzethmayr.lopitol.declarations.Citation Citation}
 * which can be applied to packages, types, or methods
 * to indicate regulatory references. Multiple citations can be grouped using the
 * {@link net.bzethmayr.lopitol.declarations.Citations Citations}
 * container annotation.
 * </p>
 * <p>
 * The {@link net.bzethmayr.lopitol.declarations.CitationUtils CitationUtils}
 * class provides utility methods for processing these annotations,
 * including formatting absolute and relative citations and retrieving citations from annotated elements.
 * </p>
 * <p>
 * The {@link net.bzethmayr.lopitol.declarations.CitedBecause CitedBecause}
 * enum defines the relationship between code elements and citations
 * (e.g., "as per", "required per", "forbidden per").
 * </p>
 * <p>
 * The {@link net.bzethmayr.lopitol.declarations.StealMe StealMe}
 * annotation marks functionality that should be extracted to external libraries.
 * </p>
 */
package net.bzethmayr.lopitol.declarations;