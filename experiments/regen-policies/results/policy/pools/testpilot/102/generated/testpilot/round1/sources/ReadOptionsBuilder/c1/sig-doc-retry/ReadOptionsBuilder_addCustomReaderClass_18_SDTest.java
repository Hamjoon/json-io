package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SDTest {

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange: create a builder and a dummy class + custom reader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        class Dummy {}

        // JsonClassReader is not a functional interface in this version of json‑io,
        // so we must provide an anonymous implementation instead of a lambda.
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader,
                               Map<String, Object> jsonObject,
                               Class<?> type) {
                return new Dummy();
            }
        };

        // Act: add the custom reader for Dummy.class
        builder.addCustomReaderClass(Dummy.class, customReader);

        // Assert: the internal customReaders map contains the entry we added
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaders");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);

        assertNotNull("customReaders map should not be null", customReaders);
        assertEquals("Custom reader should be stored for Dummy class",
                customReader, customReaders.get(Dummy.class));
    }
}
