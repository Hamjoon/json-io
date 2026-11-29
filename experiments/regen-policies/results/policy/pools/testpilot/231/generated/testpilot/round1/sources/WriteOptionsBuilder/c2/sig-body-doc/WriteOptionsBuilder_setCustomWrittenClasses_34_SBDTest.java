package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_34_SBDTest {

    // Simple dummy classes used as keys in the custom writer map
    private static class DummyOne {}
    private static class DummyTwo {}

    @Test
    public void testSetCustomWrittenClasses() {
        // Create two mock JsonClassWriter instances
        JsonWriter.JsonClassWriter writerOne = org.mockito.Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writerTwo = org.mockito.Mockito.mock(JsonWriter.JsonClassWriter.class);

        // First map – will be cleared by the subsequent call
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(DummyOne.class, writerOne);

        // Second map – the one that should remain after the call
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(DummyTwo.class, writerTwo);

        // Build the options, first setting the initial map, then the second map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setCustomWrittenClasses(firstMap);   // establish an initial custom writer
        builder.setCustomWrittenClasses(secondMap); // this call should clear the first map

        // Retrieve the built options
        WriteOptions options = builder.build();

        // Verify that only the second map's entry is present
        Map<Class<?>, JsonWriter.JsonClassWriter> result = options.getCustomWrittenClasses();
        assertEquals("Exactly one custom writer should be present after setCustomWrittenClasses", 1, result.size());
        assertTrue("Result should contain DummyTwo key", result.containsKey(DummyTwo.class));
        assertSame("The writer associated with DummyTwo should be writerTwo", writerTwo, result.get(DummyTwo.class));
        assertFalse("Result should not contain DummyOne key after being cleared", result.containsKey(DummyOne.class));
    }
}
