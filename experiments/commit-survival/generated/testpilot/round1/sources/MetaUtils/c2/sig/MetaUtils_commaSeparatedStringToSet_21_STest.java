package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;
import java.util.Collections;

public class MetaUtils_commaSeparatedStringToSet_21_STest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Simple comma‑separated values
        Set<String> simple = MetaUtils.commaSeparatedStringToSet("a,b,c");
        assertEquals(3, simple.size());
        assertTrue(simple.containsAll(Arrays.asList("a", "b", "c")));

        // 2. Values with surrounding whitespace – they should be trimmed
        Set<String> trimmed = MetaUtils.commaSeparatedStringToSet("  foo ,  bar,baz  ");
        assertEquals(3, trimmed.size());
        assertTrue(trimmed.containsAll(Arrays.asList("foo", "bar", "baz")));

        // 3. Duplicate entries – the Set should eliminate duplicates
        Set<String> duplicates = MetaUtils.commaSeparatedStringToSet("dup,dup,unique,dup");
        assertEquals(2, duplicates.size());
        assertTrue(duplicates.containsAll(Arrays.asList("dup", "unique")));

        // 4. Empty string – should result in an empty Set (not null)
        Set<String> empty = MetaUtils.commaSeparatedStringToSet("");
        assertNotNull(empty);
        assertTrue(empty.isEmpty());

        // 5. Null input – should also result in an empty Set
        Set<String> nullInput = MetaUtils.commaSeparatedStringToSet(null);
        assertNotNull(nullInput);
        assertTrue(nullInput.isEmpty());

        // 6. Leading, trailing and consecutive commas – empty tokens are ignored
        Set<String> messy = MetaUtils.commaSeparatedStringToSet(", ,alpha,,beta, ,gamma,");
        assertEquals(3, messy.size());
        assertTrue(messy.containsAll(Arrays.asList("alpha", "beta", "gamma")));
    }
}
