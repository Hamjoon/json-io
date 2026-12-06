package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_6_SBTest {

    // Simple dummy class used as a key for the permanent writer map
    private static class Dummy {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Obtain the private static BASE_WRITERS map via reflection
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Ensure a clean state before the test runs
        baseWriters.clear();

        // First writer registration
        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer1);

        // Verify that the writer was added correctly
        assertTrue("BASE_WRITERS should contain the Dummy class after first registration",
                baseWriters.containsKey(Dummy.class));
        assertSame("The stored writer should be the same instance that was added",
                writer1, baseWriters.get(Dummy.class));
        assertEquals("There should be exactly one entry after first registration",
                1, baseWriters.size());

        // Second writer registration for the same class (should replace the first)
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer2);

        // Verify replacement
        assertTrue("BASE_WRITERS should still contain the Dummy class after replacement",
                baseWriters.containsKey(Dummy.class));
        assertSame("The stored writer should be the second instance after replacement",
                writer2, baseWriters.get(Dummy.class));
        assertEquals("There should still be exactly one entry after replacement",
                1, baseWriters.size());

        // Clean up after test to avoid side‑effects for other tests
        baseWriters.clear();
    }
}
