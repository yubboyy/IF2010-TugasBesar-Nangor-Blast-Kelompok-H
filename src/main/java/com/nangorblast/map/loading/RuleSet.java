package com.nangorblast.map.loading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs a list of rules over one subject and collects every problem, in rule order. Used twice:
 * for the map on its own and for the map together with its config.
 *
 * @param <T> what the rules inspect
 */
public final class RuleSet<T> {

    private final List<ValidationRule<T>> rules;

    public RuleSet(List<ValidationRule<T>> rules) {
        this.rules = List.copyOf(rules);
    }

    public List<String> problemsIn(T subject) {
        List<String> problems = new ArrayList<>();
        for (ValidationRule<T> rule : rules) {
            problems.addAll(rule.check(subject));
        }
        return Collections.unmodifiableList(problems);
    }

    /** "Title:" followed by one "- problem" line each, the format both validators throw. */
    static String describe(String title, List<String> problems) {
        StringBuilder message = new StringBuilder(title).append(':');
        for (String problem : problems) {
            message.append(System.lineSeparator()).append("- ").append(problem);
        }
        return message.toString();
    }
}
