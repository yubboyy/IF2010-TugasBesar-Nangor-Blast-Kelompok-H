package com.nangorblast.map.loading;

import java.util.List;

/**
 * One check over a subject: a map, or a map together with its config.
 *
 * <p>Pattern: Strategy. Every F00.3 rule is its own small class, and the validators just run a list
 * of them. Adding a rule never edits the other rules or the validator (OCP).
 *
 * @param <T> what the rule inspects
 */
@FunctionalInterface
public interface ValidationRule<T> {

    /** One readable message per problem found; an empty list means the subject passes. */
    List<String> check(T subject);
}
