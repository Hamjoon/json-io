package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // First map with a dummy factory for Integer.class
        JsonReader.ClassFactory intFactory = Mockito.mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> firstMap = new HashMap<>();
        firstMap.put(Integer.class, intFactory);

        // Second map with a dummy factory for String.class (the one we will replace with)
        JsonReader.ClassFactory stringFactory = Mockito.mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> secondMap = new HashMap<>();
        secondMap.put(String.class, stringFactory);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Populate the builder with the first map using the public API (if any)
        // The builder does not expose a direct "add" method for class factories,
        // but we can call replaceClassFactories with the first map to simulate a prior state.
        builder.replaceClassFactories(firstMap);

        // Verify that the internal map currently contains the Integer entry
        Field field = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> internalMapBefore =
                (Map<Class<?>, JsonReader.ClassFactory>) field.get(builder);
        assertEquals("Initial map should contain Integer factory", 1, internalMapBefore.size());
        assertTrue("Initial map should contain Integer.class key", internalMapBefore.containsKey(Integer.class));
        assertSame("Factory instance should match the one put initially", intFactory, internalMapBefore.get(Integer.class));

        // --- Act -------------------------------------------------------------
        // Replace the factories with the second map
        builder.replaceClassFactories(secondMap);

        // --- Assert ----------------------------------------------------------
        // Retrieve the internal map again and verify it now reflects the second map only
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> internalMapAfter =
                (Map<Class<?>, JsonReader.ClassFactory>) field.get(builder);
        assertEquals("After replacement, map should contain exactly one entry", 1, internalMapAfter.size());
        assertTrue("After replacement, map should contain String.class key", internalMapAfter.containsKey(String.class));
        assertSame("Factory instance should be the new String factory", stringFactory, internalMapAfter.get(String.class));

        // Ensure the old Integer entry is no longer present
        assertFalse("Old Integer entry should have been removed", internalMapAfter.containsKey(Integer.class));
    }
}
