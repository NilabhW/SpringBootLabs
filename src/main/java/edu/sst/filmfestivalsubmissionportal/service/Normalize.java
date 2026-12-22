package edu.sst.filmfestivalsubmissionportal.service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Input clean-up shared by both services. */
final class Normalize {

    private Normalize() {
    }

    /** Trims and lower-cases each tag, dropping duplicates such as "Documentary" and "documentary". */
    static Set<String> tags(Collection<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                result.add(tag.trim().toLowerCase(Locale.ROOT));
            }
        }
        return result;
    }

    /** Tags as returned by the API: alphabetical, so responses are stable. */
    static List<String> sortedTags(Collection<String> tags) {
        return tags.stream().sorted().toList();
    }

    static String email(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    static String text(String value) {
        return value.trim();
    }

    /** Optional free text: trimmed, and a blank value is stored as null (cleared). */
    static String optionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
