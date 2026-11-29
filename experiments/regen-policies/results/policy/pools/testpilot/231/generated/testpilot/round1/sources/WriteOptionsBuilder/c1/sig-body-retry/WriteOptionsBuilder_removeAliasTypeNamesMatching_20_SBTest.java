package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#removeAliasTypeNamesMatching(String)}.
 */
public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_SBTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange: create a builder with several alias type name entries
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("com.example.Foo", "FooAlias")
                .aliasTypeName("com.example.Bar", "BarAlias")
                .aliasTypeName("org.test.FooBar", "FB");

        // Act: remove all alias entries whose type name matches the wildcard pattern
        builder.removeAliasTypeNamesMatching("com.example.*");

        // Assert: only the non‑matching entry should remain
        WriteOptions options = builder.build();

        // The WriteOptions class does not expose the alias map via a public getter in this
        // version of the library, so we obtain it reflectively.
        Field aliasField = WriteOptions.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);

        assertEquals("Exactly one alias entry should remain after removal", 1, aliasMap.size());
        assertThat("Remaining key should be the non‑matching one",
                aliasMap.keySet(),
                Matchers.containsInAnyOrder("org.test.FooBar"));
        assertEquals("Alias value should be preserved for the remaining entry",
                "FB", aliasMap.get("org.test.FooBar"));
    }
}
