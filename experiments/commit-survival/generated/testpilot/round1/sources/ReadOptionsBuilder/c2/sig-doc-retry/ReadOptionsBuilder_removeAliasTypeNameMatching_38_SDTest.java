package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReadOptionsBuilder#removeAliasTypeNameMatching(String)}.
 */
public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() {
        // Arrange: create a builder and register a few aliases.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAlias("stringAlias", String.class);                     // java.lang.String
        builder.addAlias("dateAlias", java.util.Date.class);              // java.util.Date
        builder.addAlias("listAlias", java.util.ArrayList.class);         // java.util.ArrayList

        // Verify initial state contains all three entries.
        ReadOptions beforeOptions = builder.build();
        Map<String, Class<?>> before = beforeOptions.getAliases();
        assertEquals(3, before.size());
        assertTrue(before.containsKey("stringAlias"));
        assertTrue(before.containsKey("dateAlias"));
        assertTrue(before.containsKey("listAlias"));

        // Act: remove all aliases whose fully‑qualified class name matches the pattern "java.lang.*"
        builder.removeAliasTypeNameMatching("java.lang.*");

        // Assert: only the alias whose class name starts with "java.lang." should be removed.
        ReadOptions afterOptions = builder.build();
        Map<String, Class<?>> after = afterOptions.getAliases();
        assertEquals(2, after.size());
        assertFalse("Alias for java.lang.String should have been removed", after.containsKey("stringAlias"));
        assertTrue("Alias for java.util.Date should remain", after.containsKey("dateAlias"));
        assertTrue("Alias for java.util.ArrayList should remain", after.containsKey("listAlias"));
        assertThat(after, Matchers.hasEntry("dateAlias", java.util.Date.class));
    }
}
