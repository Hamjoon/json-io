package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    // Simple dummy class used for testing
    public static class Dummy {
        // no fields needed
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Create a factory that returns a new Dummy instance
        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            // The signature of the method depends on the version of json‑io.
            // In recent versions the factory method includes the target type as a third argument.
            @Override
            public Object newInstance(JsonReader reader, JsonObject jsonObject, Class<?> type) {
                return new Dummy();
            }
        };

        // Register the factory as a permanent class factory
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, factory);

        // Use reflection to obtain the internal map that stores permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentClassFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> permanentMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Verify that the map now contains the entry we added
        assertTrue("Permanent map should contain Dummy class", permanentMap.containsKey(Dummy.class));
        assertSame("Factory instance should be the one stored in the map", factory, permanentMap.get(Dummy.class));

        // Clean up: remove the entry to avoid side‑effects for other tests
        permanentMap.remove(Dummy.class);
    }
}
