package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBDTest {

    // A simple dummy class to use as a key for the permanent reader map
    private static class DummyClass {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // Obtain the private static BASE_READERS map via reflection
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // Ensure a clean state: remove any previous entry for DummyClass
        JsonReader.JsonClassReader previous = baseReaders.remove(DummyClass.class);

        // Create a simple JsonClassReader implementation
        JsonReader.JsonClassReader dummyReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader json, Map<String, Object> map, ReadOptions options) {
                // For the purpose of this test we simply return null
                return null;
            }
        };

        // Call the method under test
        ReadOptionsBuilder.addPermanentReader(DummyClass.class, dummyReader);

        // Verify that the map now contains the entry we added
        assertTrue("BASE_READERS should contain the DummyClass key after addPermanentReader",
                baseReaders.containsKey(DummyClass.class));
        assertSame("The stored reader should be the same instance that was added",
                dummyReader, baseReaders.get(DummyClass.class));

        // Clean up: restore original state to avoid side‑effects for other tests
        baseReaders.remove(DummyClass.class);
        if (previous != null) {
            baseReaders.put(DummyClass.class, previous);
        }
    }
}
