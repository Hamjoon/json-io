package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SDTest {

    // Dummy classes used for aliasing
    public static class DummyOne {}
    public static class DummyTwo {}

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Build a ReadOptionsBuilder and add two aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.alias("one", DummyOne.class);
        builder.alias("two", DummyTwo.class);

        // Access the internal alias map via reflection (the map holds alias -> Class)
        Field aliasMapField = ReadOptionsBuilder.class.getDeclaredField("aliasMap");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(builder);

        // Verify both aliases are present before removal
        assertTrue("Alias 'one' should be present before removal", aliasMap.containsKey("one"));
        assertTrue("Alias 'two' should be present before removal", aliasMap.containsKey("two"));

        // Remove aliases whose target class name matches the wildcard pattern "*DummyOne"
        // The pattern matches the fully‑qualified name of DummyOne (e.g. com.cedarsoftware.io.ReadOptionsBuilder_removeAliasTypeNameMatching_39_SDTest$DummyOne)
        builder.removeAliasTypeNameMatching("*DummyOne");

        // After removal, only the alias for DummyTwo should remain
        assertFalse("Alias 'one' should have been removed by pattern", aliasMap.containsKey("one"));
        assertTrue("Alias 'two' should still be present", aliasMap.containsKey("two"));

        // Verify that a non‑matching pattern does not affect remaining entries
        builder.removeAliasTypeNameMatching("non.existing.*Pattern");
        assertTrue("Alias 'two' should still be present after non‑matching removal", aliasMap.containsKey("two"));
    }
}
