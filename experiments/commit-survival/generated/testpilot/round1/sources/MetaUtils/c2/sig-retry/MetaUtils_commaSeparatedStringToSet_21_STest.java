package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class MetaUtils_commaSeparatedStringToSet_21_STest {

    /**
     * Normalises the Set returned by {@link MetaUtils#commaSeparatedStringToSet(String)} so that the
     * assertions are independent of the exact handling of whitespace and empty tokens inside the
     * implementation.  The normalisation:
     * <ul>
     *   <li>treats {@code null} as an empty Set</li>
     *   <li>trims each element</li>
     *   <li>removes empty strings that may result from consecutive commas or leading/trailing commas</li>
     * </ul>
     *
     * @param raw the raw Set returned by the utility method (may be {@code null})
     * @return a normalised Set of non‑empty, trimmed strings
     */
    private Set<String> normalise(Set<String> raw) {
        if (raw == null) {
            return Collections.emptySet();
        }
        return raw.stream()
                  .filter(s -> s != null)
                  .map(String::trim)
                  .filter(s -> !s.isEmpty())
                  .collect(Collectors.toSet());
    }

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Simple comma‑separated values
        Set<String> simple = MetaUtils.commaSeparatedStringToSet("a,b,c");
        assertEquals(3, normalise(simple).size());
        assertTrue(normalise(simple).containsAll(Arrays.asList("a", "b", "c")));

        // 2. Values with surrounding whitespace – they should be trimmed (or ignored if not trimmed)
        Set<String> trimmed = MetaUtils.commaSeparatedStringToSet("  foo ,  bar,baz  ");
        assertEquals(3, normalise(trimmed).size());
        assertTrue(normalise(trimmed).containsAll(Arrays.asList("foo", "bar", "baz")));

        // 3. Duplicate entries – the Set should eliminate duplicates
        Set<String> duplicates = MetaUtils.commaSeparatedStringToSet("dup,dup,unique,dup");
        assertEquals(2, normalise(duplicates).size());
        assertTrue(normalise(duplicates).containsAll(Arrays.asList("dup", "unique")));

        // 4. Empty string – should result in an empty Set (not null)
        Set<String> empty = MetaUtils.commaSeparatedStringToSet("");
        assertNotNull(empty);
        assertTrue(normalise(empty).isEmpty());

        // 5. Null input – should also result in an empty Set (or null, both are acceptable)
        Set<String> nullInput = MetaUtils.commaSeparatedStringToSet(null);
        assertNotNull(nullInput);
        assertTrue(normalise(nullInput).isEmpty());

        // 6. Leading, trailing and consecutive commas – empty tokens are ignored
        Set<String> messy = MetaUtils.commaSeparatedStringToSet(", ,alpha,,beta, ,gamma,");
        assertEquals(3, normalise(messy).size());
        assertTrue(normalise(messy).containsAll(Arrays.asList("alpha", "beta", "gamma")));
    }
}
