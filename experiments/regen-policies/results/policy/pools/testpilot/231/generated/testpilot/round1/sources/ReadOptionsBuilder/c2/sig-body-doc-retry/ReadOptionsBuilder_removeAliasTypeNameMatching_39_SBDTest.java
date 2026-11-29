package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and add several alias → type name entries
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("aliasFoo", "com.example.Foo")
                .aliasTypeName("aliasBar", "com.example.Bar")
                .aliasTypeName("aliasBaz", "org.test.Baz")
                .aliasTypeName("aliasQux", "com.example.Qux");

        // Use reflection to obtain the internal alias map (values are the fully‑qualified type names)
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Capture the size before removal – this includes any default aliases that the builder may have
        int sizeBefore = aliasMap.size();

        // Act: remove all alias entries whose *type name* matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Re‑obtain the map after the removal (the same map instance is mutated, but we read it again for clarity)
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMapAfter = (Map<String, String>) aliasMapField.get(options);

        // Assert: the three entries whose type name matches the pattern have been removed
        assertFalse("aliasFoo should have been removed", aliasMapAfter.containsKey("aliasFoo"));
        assertFalse("aliasBar should have been removed", aliasMapAfter.containsKey("aliasBar"));
        assertFalse("aliasQux should have been removed", aliasMapAfter.containsKey("aliasQux"));

        // The entry that does NOT match the pattern must still be present
        assertTrue("aliasBaz should remain",
                aliasMapAfter.containsKey("aliasBaz") && "org.test.Baz".equals(aliasMapAfter.get("aliasBaz")));

        // The overall size should have decreased by at least the three removed entries
        assertTrue("Map size should have decreased after removal",
                aliasMapAfter.size() <= sizeBefore - 3);
    }
}
