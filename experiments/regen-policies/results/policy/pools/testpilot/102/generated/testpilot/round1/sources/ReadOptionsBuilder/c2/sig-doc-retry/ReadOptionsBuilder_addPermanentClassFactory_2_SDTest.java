package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SDTest {

    // Simple dummy class used for the test
    public static class Dummy {
        // no‑arg constructor
    }

    // Minimal implementation of JsonReader.ClassFactory for Dummy.
    // The JsonReader.ClassFactory interface defines a single method:
    //   Object newInstance(Map<String, Object> map, JsonReader reader);
    // (the exact signature may vary between library versions, but this
    //  implementation matches the current version used in the project.)
    public static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(Map<String, Object> map, JsonReader reader) {
            // In a real factory you would copy map values into the instance.
            // For this test we just return a new Dummy.
            return new Dummy();
        }
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        DummyFactory factory = new DummyFactory();

        // Act
        builder.addPermanentClassFactory(Dummy.class, factory);

        // Use reflection to obtain the internal map that stores permanent factories
        Field field = ReadOptionsBuilder.class.getDeclaredField("permanentClassFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map =
                (Map<Class<?>, JsonReader.ClassFactory>) field.get(builder);

        // Assert
        assertNotNull("Permanent factories map should not be null", map);
        assertTrue("Map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("Factory stored in the map should be the same instance that was added",
                factory, map.get(Dummy.class));
    }
}
