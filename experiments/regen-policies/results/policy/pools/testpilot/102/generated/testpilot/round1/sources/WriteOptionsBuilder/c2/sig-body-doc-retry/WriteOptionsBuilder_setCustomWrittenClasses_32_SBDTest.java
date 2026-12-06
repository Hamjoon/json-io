package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_32_SBDTest {

    @Test
    public void testSetCustomWrittenClasses() {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // First call – add a single custom writer for String.class
        // -----------------------------------------------------------------
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        firstMap.put(String.class, writer1);

        builder.setCustomWrittenClasses(firstMap);
        WriteOptions optsAfterFirst = builder.build();

        // Verify that the map contains exactly the entry we added
        Map<Class<?>, JsonWriter.JsonClassWriter> firstCustomMap = optsAfterFirst.getCustomWrittenClasses();
        assertEquals("Map should contain exactly one entry after first call", 1, firstCustomMap.size());
        assertSame("The writer for String.class should be the one we supplied", writer1,
                firstCustomMap.get(String.class));

        // -----------------------------------------------------------------
        // Second call – replace with a different custom writer for Integer.class
        // -----------------------------------------------------------------
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        secondMap.put(Integer.class, writer2);

        builder.setCustomWrittenClasses(secondMap);
        WriteOptions optsAfterSecond = builder.build();

        // Verify that the previous entry has been cleared and only the new one exists
        Map<Class<?>, JsonWriter.JsonClassWriter> secondCustomMap = optsAfterSecond.getCustomWrittenClasses();
        assertEquals("Map should contain exactly one entry after second call", 1, secondCustomMap.size());
        assertNull("String.class entry should have been cleared", secondCustomMap.get(String.class));
        assertSame("The writer for Integer.class should be the one we supplied", writer2,
                secondCustomMap.get(Integer.class));
    }
}
