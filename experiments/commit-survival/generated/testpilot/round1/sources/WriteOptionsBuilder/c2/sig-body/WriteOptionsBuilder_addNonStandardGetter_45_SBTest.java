package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SBTest {

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a builder and a dummy class to use as the target type
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy { /* no members needed – only the Class object is required */ }

        // Act – add a non‑standard getter mapping
        builder.addNonStandardGetter(Dummy.class, "fieldA", "getterA");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object the map 'nonStandardGetters' holds the data
        Field mapField = options.getClass().getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) mapField.get(options);

        // Assert – the map contains the expected entry
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain the Dummy class as a key", nonStandardGetters.containsKey(Dummy.class));

        Map<String, String> innerMap = nonStandardGetters.get(Dummy.class);
        assertEquals("Inner map should contain exactly one entry after first add", 1, innerMap.size());
        assertEquals("Getter name for fieldA should be getterA", "getterA", innerMap.get("fieldA"));

        // Act – add a second getter for the same class and verify the map grows correctly
        builder.addNonStandardGetter(Dummy.class, "fieldB", "getterB");

        // The same inner map instance should now contain two entries
        assertEquals("Inner map should contain two entries after second add", 2, innerMap.size());
        assertEquals("Getter name for fieldB should be getterB", "getterB", innerMap.get("fieldB"));
    }
}
