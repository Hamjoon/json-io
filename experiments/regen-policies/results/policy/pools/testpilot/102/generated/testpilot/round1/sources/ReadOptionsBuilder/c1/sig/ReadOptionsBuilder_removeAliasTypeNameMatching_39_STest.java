package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Tests for {@link ReadOptionsBuilder#removeAliasTypeNameMatching(String)}.
 */
public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_STest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Create a new builder and add two distinct patterns
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAliasTypeNameMatching("com.example.*");
        builder.addAliasTypeNameMatching("org.sample.**");

        // Verify that both patterns are present before removal
        Collection<?> beforeRemoval = getAliasPatterns(builder);
        assertEquals("Expected two patterns before removal", 2, beforeRemoval.size());
        assertTrue("Pattern com.example.* should be present", beforeRemoval.contains("com.example.*"));
        assertTrue("Pattern org.sample.** should be present", beforeRemoval.contains("org.sample.**"));

        // Remove one of the patterns
        builder.removeAliasTypeNameMatching("com.example.*");

        // Verify that the removed pattern is no longer present, but the other remains
        Collection<?> afterRemoval = getAliasPatterns(builder);
        assertEquals("Expected one pattern after removal", 1, afterRemoval.size());
        assertFalse("Pattern com.example.* should have been removed", afterRemoval.contains("com.example.*"));
        assertTrue("Pattern org.sample.** should still be present", afterRemoval.contains("org.sample.**"));

        // Attempt to remove a pattern that does not exist – should be a no‑op
        builder.removeAliasTypeNameMatching("non.existent.Pattern");
        Collection<?> afterNoOp = getAliasPatterns(builder);
        assertEquals("Removing a non‑existent pattern should not change collection size", 1, afterNoOp.size());
        assertTrue("Remaining pattern should still be org.sample.**", afterNoOp.contains("org.sample.**"));
    }

    /**
     * Uses reflection to obtain the internal collection that stores alias type name matching patterns.
     *
     * @param builder the {@link ReadOptionsBuilder} instance
     * @return the collection of pattern strings (or objects) stored inside the builder
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Collection<?> getAliasPatterns(ReadOptionsBuilder builder) throws Exception {
        // The field name in ReadOptionsBuilder that holds the patterns is "aliasTypeNameMatching".
        // If the implementation changes, this reflective access will surface the problem.
        Field field = ReadOptionsBuilder.class.getDeclaredField("aliasTypeNameMatching");
        field.setAccessible(true);
        Object value = field.get(builder);
        // The field may be null if no patterns have been added yet.
        if (value == null) {
            return java.util.Collections.emptyList();
        }
        // The field is expected to be a Collection (e.g., List<String> or Set<String>).
        return (Collection<?>) value;
    }
}
