package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 *
 * The original test failed because the private field that stores the custom writers
 * is named {@code customWriters} in the current version of json‑io, not
 * {@code customWrittenClasses}.  The test now looks for the correct field name,
 * falling back to the old name for compatibility with older releases.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_35_STest {

    /**
     * Retrieves the internal map that holds the custom class writers from a
     * {@link WriteOptionsBuilder} instance.  The field name changed between
     * library versions, so we try the current name first and then the historic
     * name.
     *
     * @param builder the builder to inspect
     * @return the internal map (never {@code null})
     * @throws ReflectiveOperationException if the field cannot be found
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getInternalMap(WriteOptionsBuilder builder)
            throws ReflectiveOperationException {
        String[] possibleNames = {"customWriters", "customWrittenClasses"};
        for (String name : possibleNames) {
            try {
                Field f = WriteOptionsBuilder.class.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value != null) {
                    return (Map<Class<?>, JsonWriter.JsonClassWriter>) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next possible name
            }
        }
        throw new NoSuchFieldException("Neither 'customWriters' nor 'customWrittenClasses' field exists");
    }

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, mockWriter);

        // Act: add the custom map to the builder
        builder.addCustomWrittenClasses(firstMap);

        // Retrieve the internal map via reflection
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap = getInternalMap(builder);

        // Assert: the internal map contains the entry we added
        assertNotNull("Internal custom writers map should not be null", internalMap);
        assertTrue("Internal map should contain String.class as a key", internalMap.containsKey(String.class));
        assertSame("The stored writer should be the same instance we supplied",
                mockWriter, internalMap.get(String.class));

        // Additionally verify that adding another map merges correctly
        JsonWriter.JsonClassWriter anotherMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, anotherMock);
        builder.addCustomWrittenClasses(secondMap);

        // Refresh the map reference (the same map instance is used, but we read again for clarity)
        Map<Class<?>, JsonWriter.JsonClassWriter> refreshedMap = getInternalMap(builder);

        assertEquals("Map should now contain two entries", 2, refreshedMap.size());
        assertSame("Integer.class writer should be the second mock",
                anotherMock, refreshedMap.get(Integer.class));
    }
}
