package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBDTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // Arrange: create a mock JsonClassReader
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // Use reflection to obtain the private static BASE_READERS map
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // Ensure a clean state before the test
        baseReaders.remove(Dummy.class);

        // Pre‑condition: the map must not contain the Dummy class
        assertFalse("BASE_READERS should not contain Dummy before adding", baseReaders.containsKey(Dummy.class));

        // Act: add the permanent reader
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // Assert: the map now contains the entry and the stored reader is the same instance we passed
        assertTrue("BASE_READERS should contain Dummy after adding", baseReaders.containsKey(Dummy.class));
        assertSame("The stored reader must be the same instance that was added",
                mockReader, baseReaders.get(Dummy.class));

        // Clean‑up: remove the test entry to avoid side‑effects for other tests
        baseReaders.remove(Dummy.class);
    }
}
