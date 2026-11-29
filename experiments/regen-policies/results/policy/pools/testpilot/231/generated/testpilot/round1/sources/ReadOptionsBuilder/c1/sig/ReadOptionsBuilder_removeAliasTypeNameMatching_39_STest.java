package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_STest {

    @Test
    public void testRemoveAliasTypeNameMatching() {
        // Arrange: create a builder and add several alias mappings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addAlias("foo", "com.example.Foo");
        builder.addAlias("bar", "com.example.Bar");
        builder.addAlias("baz", "org.other.Baz");

        // Act: remove all aliases whose *type name* matches the given regex pattern
        // The pattern is a regular expression, so we escape the dot characters.
        builder.removeAliasTypeNameMatching("com\\.example\\..*");

        // Build the ReadOptions instance and retrieve the resulting alias map
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getAliasMap();

        // Assert: only the alias that does NOT match the pattern should remain
        assertEquals("Exactly one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Alias map should contain the 'baz' entry", aliasMap.containsKey("baz"));
        assertEquals("org.other.Baz", aliasMap.get("baz"));

        // Also verify that the removed aliases are indeed absent
        assertFalse("Alias 'foo' should have been removed", aliasMap.containsKey("foo"));
        assertFalse("Alias 'bar' should have been removed", aliasMap.containsKey("bar"));
    }
}
