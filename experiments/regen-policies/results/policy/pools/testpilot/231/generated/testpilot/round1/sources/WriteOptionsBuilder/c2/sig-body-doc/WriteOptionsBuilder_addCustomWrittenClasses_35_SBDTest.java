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

/**
 * Tests the {@code addCustomWrittenClasses} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_35_SBDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a map with a single custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter<String> writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);

        // Act – add the first map
        builder.addCustomWrittenClasses(firstMap);

        // Use reflection to obtain the internal customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Assert – the map contains the entry we added
        assertEquals("Map should contain exactly one entry after first addition", 1, customMap.size());
        assertSame("The stored writer should be the same instance that was added", writer1, customMap.get(String.class));

        // Arrange – add a second custom writer for a different class
        JsonWriter.JsonClassWriter<Integer> writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);

        // Act – add the second map
        builder.addCustomWrittenClasses(secondMap);

        // Assert – both entries are now present
        assertEquals("Map should contain two entries after second addition", 2, customMap.size());
        assertSame("Writer for String should still be the original instance", writer1, customMap.get(String.class));
        assertSame("Writer for Integer should be the newly added instance", writer2, customMap.get(Integer.class));
    }
}
