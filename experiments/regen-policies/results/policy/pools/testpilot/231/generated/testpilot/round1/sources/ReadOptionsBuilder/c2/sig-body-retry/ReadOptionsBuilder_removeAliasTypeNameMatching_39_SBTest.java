package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Create the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // Inside the options object there is a Map<String,String> called 'aliasTypeNames'
        Field aliasMapField = optionsObj.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(optionsObj);

        // Remember the original size – the builder ships with a number of default aliases
        int originalSize = aliasMap.size();

        // Populate the map with several entries
        aliasMap.put("a1", "com.example.Foo");
        aliasMap.put("a2", "com.example.Bar");
        aliasMap.put("a3", "org.test.Baz");

        // Verify that the three new entries have been added
        assertEquals(originalSize + 3, aliasMap.size());
        assertTrue(aliasMap.containsValue("com.example.Foo"));
        assertTrue(aliasMap.containsValue("com.example.Bar"));
        assertTrue(aliasMap.containsValue("org.test.Baz"));

        // Remove alias type names that match the wildcard pattern "com.example.*"
        builder.removeAliasTypeNameMatching("com.example.*");

        // After removal only the entry with value "org.test.Baz" should remain
        assertEquals(originalSize + 1, aliasMap.size());
        assertTrue(aliasMap.containsKey("a3"));
        assertEquals("org.test.Baz", aliasMap.get("a3"));
    }
}
