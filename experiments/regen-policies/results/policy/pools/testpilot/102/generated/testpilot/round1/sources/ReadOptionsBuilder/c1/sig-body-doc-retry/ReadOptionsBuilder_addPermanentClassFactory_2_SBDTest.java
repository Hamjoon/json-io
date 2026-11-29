package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBDTest {

    // Simple class used for testing
    public static class Dummy {
        // no‑arg constructor
    }

    // Simple factory that creates a Dummy instance
    public static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object createObject(Map<String, Object> map, Class<?> type) {
            // The type argument is ignored for this simple test – we always return a Dummy.
            return new Dummy();
        }
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange: create a factory instance
        DummyFactory factory = new DummyFactory();

        // Act: add the factory to the builder
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, factory);

        // Use reflection to obtain the private static map that stores the factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Assert: the map contains the entry we just added
        assertTrue("Factory map should contain Dummy class", factories.containsKey(Dummy.class));
        assertSame("Stored factory should be the same instance that was added",
                factory, factories.get(Dummy.class));

        // Cleanup: remove the entry to avoid side‑effects for other tests
        factories.remove(Dummy.class);
    }
}
