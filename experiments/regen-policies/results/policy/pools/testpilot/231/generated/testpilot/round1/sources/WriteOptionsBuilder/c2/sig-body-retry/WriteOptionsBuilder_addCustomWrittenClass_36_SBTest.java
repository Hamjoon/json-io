package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClass_36_SBTest {

    // a simple dummy class to use as the key in the custom writer map
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // arrange – create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // JsonClassWriter is a raw (non‑generic) inner interface, so we use the raw type here
        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter mockWriter = (JsonWriter.JsonClassWriter) Mockito.mock(JsonWriter.JsonClassWriter.class);

        // act – add the custom writer and obtain the built options
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(Dummy.class, mockWriter);
        WriteOptions options = builder.build();

        // assert – the builder should be returned for fluent chaining
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // use reflection to get the internal map (it is package‑private in the library)
        Field mapField = WriteOptions.class.getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);

        // the map must contain exactly the entry we added
        assertNotNull("customWrittenClasses map should not be null", customMap);
        assertEquals("customWrittenClasses map should contain exactly one entry", 1, customMap.size());
        assertTrue("customWrittenClasses map should contain the Dummy class as key", customMap.containsKey(Dummy.class));
        assertSame("The stored writer must be the same mock that was supplied", mockWriter, customMap.get(Dummy.class));
    }
}
