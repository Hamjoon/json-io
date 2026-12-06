package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBTest {

    // A simple dummy class used only for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Obtain the private static map that stores the permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Ensure a clean state for the dummy class
        factories.remove(Dummy.class);

        // Verify the map does not contain the dummy class before the call
        assertFalse("Map should not contain Dummy before adding", factories.containsKey(Dummy.class));

        // Create a simple factory implementation (empty implementation because ClassFactory has no abstract methods)
        JsonReader.ClassFactory firstFactory = new JsonReader.ClassFactory() {};

        // Add the factory using the method under test
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, firstFactory);

        // Verify that the map now contains the entry with the exact factory instance
        assertTrue("Map should contain Dummy after adding", factories.containsKey(Dummy.class));
        assertSame("Stored factory should be the one that was added", firstFactory, factories.get(Dummy.class));

        // Add a second factory for the same class to ensure it overwrites the previous one
        JsonReader.ClassFactory secondFactory = new JsonReader.ClassFactory() {};

        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, secondFactory);

        // Verify that the entry was replaced
        assertSame("Factory should be replaced by the second one", secondFactory, factories.get(Dummy.class));

        // Clean up to avoid side‑effects for other tests
        factories.remove(Dummy.class);
    }
}
