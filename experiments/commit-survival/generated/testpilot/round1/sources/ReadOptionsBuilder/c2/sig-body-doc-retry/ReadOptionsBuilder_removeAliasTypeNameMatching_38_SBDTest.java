package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register several alias → type name pairs
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("foo", "com.example.Foo");
        builder.aliasTypeName("bar", "com.example.Bar");
        builder.aliasTypeName("baz", "org.test.Baz");

        // Use reflection to obtain the internal alias map from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Capture the size before removal – the map may already contain many default entries
        int sizeBefore = aliasMap.size();

        // Act – remove all alias entries whose type name matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Re‑obtain the map (the same instance is mutated, but we keep the reference)
        // Verify that the two entries we added that match the pattern are gone
        Map<String, String> matchingEntries = aliasMap.entrySet()
                .stream()
                .filter(e -> e.getValue().startsWith("com.example."))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        assertTrue("All entries with type name starting with com.example. should have been removed",
                matchingEntries.isEmpty());

        // Verify that the non‑matching entry we added is still present
        assertTrue("Remaining entry should be the one with key 'baz'",
                aliasMap.containsKey("baz"));
        assertEquals("org.test.Baz", aliasMap.get("baz"));

        // Verify that the overall size decreased exactly by the number of removed entries (2)
        int expectedSizeAfter = sizeBefore - 2; // we added two matching aliases
        assertEquals("Map size should have decreased by the number of removed entries",
                expectedSizeAfter, aliasMap.size());

        // Additional sanity check – removing with a pattern that matches nothing leaves the map unchanged
        int sizeBeforeSecondRemoval = aliasMap.size();
        builder.removeAliasTypeNameMatching("non.existing.*");
        assertEquals("Map size should stay the same when pattern matches nothing",
                sizeBeforeSecondRemoval, aliasMap.size());
    }
}
