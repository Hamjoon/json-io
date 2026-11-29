package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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
        builder.addAlias("fooAlias", "com.example.Foo");
        builder.addAlias("barAlias", "org.test.Bar");
        builder.addAlias("bazAlias", "com.example.sub.Baz");

        // Verify initial state contains all three entries.
        Map<String, String> before = builder.getAliases();
        assertEquals(3, before.size());
        assertTrue(before.containsKey("fooAlias"));
        assertTrue(before.containsKey("barAlias"));
        assertTrue(before.containsKey("bazAlias"));

        // Act: remove all aliases whose fully‑qualified class name matches the pattern "com.example.*"
        builder.removeAliasTypeNameMatching("com.example.*");

        // Assert: only the alias whose class name starts with "com.example." should be removed.
        Map<String, String> after = builder.getAliases();
        assertEquals(1, after.size());
        assertFalse("Alias for com.example.Foo should have been removed", after.containsKey("fooAlias"));
        assertFalse("Alias for com.example.sub.Baz should have been removed", after.containsKey("bazAlias"));
        assertTrue("Alias for org.test.Bar should remain", after.containsKey("barAlias"));
        assertThat(after, Matchers.hasEntry("barAlias", "org.test.Bar"));
    }
}
