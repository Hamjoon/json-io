package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBDTest {

    // a simple class used only for the test
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // Arrange – obtain the private static map that holds the permanent readers
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // Ensure a clean state for the key we are going to use
        baseReaders.remove(Dummy.class);

        // Act – add a permanent reader for Dummy.class
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // Assert – the map now contains the entry and the stored value is the same instance we passed
        assertTrue("BASE_READERS should contain the Dummy class after addPermanentReader",
                baseReaders.containsKey(Dummy.class));
        assertSame("The stored JsonClassReader must be the same instance that was added",
                mockReader, baseReaders.get(Dummy.class));

        // Clean‑up – remove the test entry so it does not affect other tests
        baseReaders.remove(Dummy.class);
    }
}
