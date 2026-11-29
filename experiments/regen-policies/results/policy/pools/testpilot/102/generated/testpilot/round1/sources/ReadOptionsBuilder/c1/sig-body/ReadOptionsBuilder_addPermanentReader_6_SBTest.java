package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBTest {

    // a simple dummy class to use as a key in the permanent‑reader map
    private static class TestClass {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // Obtain the private static BASE_READERS map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(null);

        // Ensure a clean state for the test key
        Class<?> key = TestClass.class;
        JsonReader.JsonClassReader original = baseReaders.remove(key);

        // Create a mock JsonClassReader
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // Invoke the method under test
        ReadOptionsBuilder.addPermanentReader(key, mockReader);

        // Verify that the map now contains the entry and that the stored value is the mock we added
        assertTrue("BASE_READERS should contain the test key after addPermanentReader", baseReaders.containsKey(key));
        assertSame("The stored reader should be the same instance that was added", mockReader, baseReaders.get(key));

        // Clean up: restore original state to avoid side‑effects for other tests
        baseReaders.remove(key);
        if (original != null) {
            baseReaders.put(key, original);
        }
    }
}
