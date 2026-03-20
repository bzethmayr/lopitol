/**
 * Utility package for string analysis and manipulation.
 * <p>
 * This package provides utilities for string analysis operations including:
 * <ul>
 *   <li>Z-function computation for efficient string matching</li>
 *   <li>Maximum prefix calculation for string overlap detection</li>
 * </ul>
 * 
 * The {@link net.bzethmayr.lopitol.util.StringAnalysisUtils} class contains static methods for:
 * <ul>
 *   <li>{@link net.bzethmayr.lopitol.util.StringAnalysisUtils#zFunction(String)} - Computes the Z-function for a given string</li>
 *   <li>{@link net.bzethmayr.lopitol.util.StringAnalysisUtils#maximumPrefix(String, String)} - Finds the maximum overlap prefix between two strings</li>
 *   <li>{@link net.bzethmayr.lopitol.util.StringAnalysisUtils#maximumPrefix(String, String, String)} - Finds the maximum overlap prefix with a custom separator</li>
 * </ul>
 */
@StealMe
package net.bzethmayr.lopitol.util;

import net.bzethmayr.lopitol.declarations.StealMe;
