package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClass_36_STest {

    // a simple dummy class used for the custom writer registration
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // arrange – create the builder and a mock custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter<Dummy> mockWriter = (JsonWriter.JsonClassWriter<Dummy>) Mockito.mock(JsonWriter.JsonClassWriter.class);

        // act – register the custom writer and build the options
        builder.addCustomWrittenClass(Dummy.class, mockWriter);
        WriteOptions options = builder.build();

        // assert – the internal map of custom writers contains the entry we added
        // the map is a private field named "customWriters" inside WriteOptions
        Field field = WriteOptions.class.getDeclaredField("customWriters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter<?>> customMap = (Map<Class<?>, JsonWriter.JsonClassWriter<?>>) field.get(options);

        assertNotNull("customWriters map should not be null", customMap);
        assertTrue("customWriters map should contain the Dummy class", customMap.containsKey(Dummy.class));
        assertSame("The stored writer should be the same instance that was added", mockWriter, customMap.get(Dummy.class));
    }
}
