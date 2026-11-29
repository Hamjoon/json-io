package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class WriteOptionsBuilder_addCustomWrittenClasses_35_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a mock JsonClassWriter and a map containing it
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act – add the custom map to a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClasses(customMap);

        // Use reflection to obtain the private field that stores the custom writers.
        // The map lives inside the WriteOptions instance held by the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        Field customField = writeOptions.getClass().getDeclaredField("customWrittenClasses");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customField.get(writeOptions);

        // Assert – the internal map should contain the entry we added
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        assertEquals("Internal map should contain exactly one entry", 1, internalMap.size());
        assertSame("The stored writer should be the same instance that was supplied",
                mockWriter, internalMap.get(String.class));

        // Add a second entry and verify that the map merges correctly
        JsonWriter.JsonClassWriter anotherMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, anotherMock);
        builder.addCustomWrittenClasses(secondMap);

        // Re‑read the field after the second addition
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> mergedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customField.get(writeOptions);

        assertEquals("After merging, map should contain two entries", 2, mergedMap.size());
        assertSame("First writer should still be present", mockWriter, mergedMap.get(String.class));
        assertSame("Second writer should be present", anotherMock, mergedMap.get(Integer.class));
    }
}
