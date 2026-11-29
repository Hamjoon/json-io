package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBDTest {

    @Test
    public void testAddPermanentReader() throws Exception {
        // Arrange: create a mock JsonClassReader and choose a test key class
        JsonReader.JsonClassReader mockReader = org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);
        Class<?> testClass = String.class;   // any class is fine for the test

        // Use reflection to obtain the private static BASE_READERS map
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // Ensure a clean state before the test
        JsonReader.JsonClassReader previous = baseReaders.remove(testClass);
        try {
            assertNull("Map should not contain the test class before adding", baseReaders.get(testClass));

            // Act: add the permanent reader
            ReadOptionsBuilder.addPermanentReader(testClass, mockReader);

            // Assert: the map now contains the entry and the stored reader is the same instance
            assertTrue("BASE_READERS should contain the test class after adding", baseReaders.containsKey(testClass));
            assertSame("Stored reader should be the same instance that was added", mockReader, baseReaders.get(testClass));
        } finally {
            // Clean‑up: restore original state to avoid side‑effects for other tests
            if (previous != null) {
                baseReaders.put(testClass, previous);
            } else {
                baseReaders.remove(testClass);
            }
        }
    }
}
