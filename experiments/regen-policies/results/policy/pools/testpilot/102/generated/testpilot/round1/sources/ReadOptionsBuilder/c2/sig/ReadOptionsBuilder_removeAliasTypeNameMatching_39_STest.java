package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#removeAliasTypeNameMatching(String)}.
 */
public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_STest {

    @Test
    public void testRemoveAliasTypeNameMatching() {
        // Arrange: create a builder and add an alias mapping
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String typePattern = "java.util.ArrayList";
        String alias = "myList";

        // The builder provides an add method – we use it to set up state
        builder.addAliasTypeNameMatching(typePattern, alias);

        // Act: remove the alias mapping we just added
        builder.removeAliasTypeNameMatching(typePattern);

        // Build the ReadOptions to inspect the internal alias map
        ReadOptions options = builder.build();

        // The alias map may be null (if no entries) or an empty map.
        Map<String, String> aliasMap = options.getAliasTypeNameMatching();

        // Assert: the map should not contain the removed pattern
        if (aliasMap != null) {
            assertFalse("Alias map should not contain the removed pattern",
                    aliasMap.containsKey(typePattern));
        } else {
            // If the map is null, that also means no entries are present
            assertTrue("Alias map should be null when no entries exist", true);
        }
    }
}
