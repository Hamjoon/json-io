package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Map;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_STest {

    @Test
    public void testRemoveAliasTypeNameMatching() {
        // Arrange: create a builder and add several alias mappings using real classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addAlias("foo", String.class)      // java.lang.String
                .addAlias("bar", Integer.class)     // java.lang.Integer
                .addAlias("baz", Date.class);       // java.util.Date

        // Act: remove all aliases whose *type name* matches the given regex pattern
        // The pattern matches any class in the java.lang package.
        builder.removeAliasTypeNameMatching("java\\.lang\\..*");

        // Build the ReadOptions instance and retrieve the resulting alias map
        ReadOptions options = builder.build();
        Map<String, Class<?>> aliasMap = options.getAliases();

        // Assert: only the alias that does NOT match the pattern should remain
        assertEquals("Exactly one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Alias map should contain the 'baz' entry", aliasMap.containsKey("baz"));
        assertEquals(Date.class, aliasMap.get("baz"));

        // Also verify that the removed aliases are indeed absent
        assertFalse("Alias 'foo' should have been removed", aliasMap.containsKey("foo"));
        assertFalse("Alias 'bar' should have been removed", aliasMap.containsKey("bar"));
    }
}
