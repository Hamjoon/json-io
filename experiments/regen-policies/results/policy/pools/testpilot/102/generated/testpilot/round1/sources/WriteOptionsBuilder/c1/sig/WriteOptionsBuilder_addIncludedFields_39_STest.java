package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_39_STest {

    // Simple POJO used only for the class key in the map
    private static class Dummy {
        public String a;
        public int b;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Prepare a map of class → field names
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Dummy.class, Arrays.asList("a", "b"));

        // Build the options using the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // Use reflection to obtain the private field that stores the map
        Field f = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> storedMap = (Map<Class<?>, Collection<String>>) f.get(builder);

        // Verify that the map stored inside the builder is exactly the one we supplied
        assertNotNull("The internal includedFields map should not be null", storedMap);
        assertEquals("The internal map should contain exactly one entry", 1, storedMap.size());
        assertTrue("The internal map should contain the Dummy class as a key", storedMap.containsKey(Dummy.class));
        assertEquals("The field collection for Dummy should match the supplied collection",
                new HashSet<>(Arrays.asList("a", "b")),
                new HashSet<>(storedMap.get(Dummy.class)));
    }
}
