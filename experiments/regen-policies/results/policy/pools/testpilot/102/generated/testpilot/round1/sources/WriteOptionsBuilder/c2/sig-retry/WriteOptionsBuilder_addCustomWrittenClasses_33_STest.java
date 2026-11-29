package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_33_STest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a map with a dummy writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy {}

        // Use an anonymous class because JsonClassWriter is not a functional interface
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) {
                // no‑op writer for testing
            }
        };

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(Dummy.class, dummyWriter);

        // Act – add the custom map to the builder
        builder.addCustomWrittenClasses(customMap);

        // Build the WriteOptions instance to inspect its internal state
        WriteOptions options = builder.build();

        // Assert – the internal customWrittenClasses map contains the entry we added
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) getPrivateField(options, "customWrittenClasses");

        assertNotNull("customWrittenClasses map should not be null", internalMap);
        assertSame("The writer stored in the options must be the same instance we supplied",
                dummyWriter, internalMap.get(Dummy.class));
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy in case the field is declared in a superclass
        while (cls != null) {
            try {
                field = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found on " + target.getClass());
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
