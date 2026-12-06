package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_17_SDTest {

    // Simple dummy class used for the custom reader test
    public static class Dummy {
        // no fields needed
    }

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange: create a builder and a custom reader that returns a new Dummy instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonClassReader is not a functional interface in this version of the library,
        // so we create an anonymous subclass that overrides the read method.
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader, Object jsonObject, Type type) {
                return new Dummy();
            }
        };

        // Act: add the custom reader and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.addCustomReaderClass(Dummy.class, customReader);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("addCustomReaderClass should return the same builder instance for chaining",
                builder, returned);

        // Use reflection to access the private map that stores custom readers
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaders");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);

        // Verify that the map now contains the Dummy class key and the exact customReader instance
        assertTrue("Custom readers map should contain the Dummy class after addition",
                customReaders.containsKey(Dummy.class));
        assertSame("The stored custom reader should be the same instance that was added",
                customReader, customReaders.get(Dummy.class));
    }
}
