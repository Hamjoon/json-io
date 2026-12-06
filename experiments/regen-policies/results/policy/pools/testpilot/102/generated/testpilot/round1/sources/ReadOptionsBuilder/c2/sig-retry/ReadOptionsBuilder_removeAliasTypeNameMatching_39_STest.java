package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#removeAliasTypeNameMatching(String)}.
 * <p>
 * The original test attempted to use {@code addAliasTypeNameMatching} and
 * {@code getAliasTypeNameMatching}, which are not present in the version of
 * {@code json-io} used for this kata.  The test has been rewritten to use the
 * available API:
 * <ul>
 *   <li>{@link ReadOptionsBuilder#addAlias(String, String)} – adds an exact
 *       type‑name alias.</li>
 *   <li>{@link ReadOptionsBuilder#removeAliasTypeNameMatching(String)} – the
 *       method under test; it should safely ignore patterns that do not match
 *       any existing alias.</li>
 *   <li>{@link ReadOptions#getAlias()} – retrieves the map of exact type‑name
 *       aliases.</li>
 * </ul>
 * The test verifies that invoking {@code removeAliasTypeNameMatching} with a
 * pattern that does not correspond to any alias leaves the existing alias map
 * untouched.
 */
public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_STest {

    @Test
    public void testRemoveAliasTypeNameMatchingDoesNotAffectUnrelatedAliases() {
        // Arrange: create a builder and add an exact type‑name alias
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String typeName = "java.util.ArrayList";
        String alias = "myList";

        // The builder provides an addAlias method – we use it to set up state
        builder.addAlias(typeName, alias);

        // Act: attempt to remove an alias using a pattern that does NOT match
        // the previously added type name.  The method should simply ignore the
        // request without throwing an exception or altering the alias map.
        builder.removeAliasTypeNameMatching("non.existent.pattern.*");

        // Build the ReadOptions to inspect the internal alias map
        ReadOptions options = builder.build();

        // The alias map is obtained via getAlias()
        Map<String, String> aliasMap = options.getAlias();

        // Assert: the map should still contain the original entry
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the original type name",
                aliasMap.containsKey(typeName));
        assertEquals("Alias value should match the one that was added",
                alias, aliasMap.get(typeName));
    }
}
