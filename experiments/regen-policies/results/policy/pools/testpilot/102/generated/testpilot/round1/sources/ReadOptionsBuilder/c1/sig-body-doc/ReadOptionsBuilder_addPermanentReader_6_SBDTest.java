package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBDTest {

    @Test
    public void testAddPermanentReader() throws Exception {
        // Obtain the private static BASE_READERS map via reflection
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // Record the original size so we can verify the map grows by one
        int originalSize = baseReaders.size();

        // Use a distinct test class to avoid colliding with existing entries
        class DummyClass {}

        // Create a mock JsonClassReader
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // Add the permanent reader
        ReadOptionsBuilder.addPermanentReader(DummyClass.class, mockReader);

        try {
            // Verify the map now contains the new entry
            assertEquals("BASE_READERS should have grown by one entry", originalSize + 1, baseReaders.size());
            assertTrue("BASE_READERS should contain the DummyClass key", baseReaders.containsKey(DummyClass.class));
            assertSame("The stored reader should be the same instance that was added",
                    mockReader, baseReaders.get(DummyClass.class));
        } finally {
            // Clean up: remove the entry to keep static state unchanged for other tests
            baseReaders.remove(DummyClass.class);
        }
    }
}
