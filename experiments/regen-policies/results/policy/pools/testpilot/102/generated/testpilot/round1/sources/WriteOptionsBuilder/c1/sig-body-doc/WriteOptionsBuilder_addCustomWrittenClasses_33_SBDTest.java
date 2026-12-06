package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.mockito.Mockito.mock;

/**
 * Tests the {@code addCustomWrittenClasses} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_33_SBDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a map with a custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter<String> mockWriter = (JsonWriter.JsonClassWriter<String>) mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act – add the custom map to the builder
        builder.addCustomWrittenClasses(customMap);

        // Use reflection to obtain the internal options.customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customWrittenClassesField = options.getClass().getDeclaredField("customWrittenClasses");
        customWrittenClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customWrittenClassesField.get(options);

        // Assert – the internal map contains the entry we added
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        assertTrue("Internal map should contain the String class key", internalMap.containsKey(String.class));
        assertSame("The writer stored in the internal map should be the same instance that was added",
                mockWriter, internalMap.get(String.class));
    }
}
