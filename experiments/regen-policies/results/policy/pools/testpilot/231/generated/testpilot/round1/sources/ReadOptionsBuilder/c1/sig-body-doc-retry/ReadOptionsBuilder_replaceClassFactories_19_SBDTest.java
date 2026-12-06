package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SBDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Create a builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to obtain the private 'options' field inside the builder
        // and then the private 'classFactoryMap' field inside the options object.
        // -----------------------------------------------------------------
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> internalMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // -----------------------------------------------------------------
        // Seed the internal map with a dummy entry to verify that it gets cleared.
        // -----------------------------------------------------------------
        // ArrayFactory requires the component type in its constructor.
        internalMap.put(String.class, new ArrayFactory<>(String.class));
        assertEquals("Pre‑condition: map should contain the dummy entry", 1, internalMap.size());
        assertTrue(internalMap.containsKey(String.class));

        // -----------------------------------------------------------------
        // Prepare a new factories map that will replace the existing one.
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.ClassFactory> newFactories = new HashMap<>();
        newFactories.put(Integer.class, new EnumClassFactory());

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        builder.replaceClassFactories(newFactories);

        // -----------------------------------------------------------------
        // Verify that the internal map now contains ONLY the new entry.
        // -----------------------------------------------------------------
        assertEquals("Map should contain exactly one entry after replacement", 1, internalMap.size());
        assertFalse("Old entry should have been removed", internalMap.containsKey(String.class));
        assertTrue("New entry should be present", internalMap.containsKey(Integer.class));
        assertSame("The stored factory should be the same instance supplied",
                newFactories.get(Integer.class), internalMap.get(Integer.class));
    }
}
