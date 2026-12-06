package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_32_STest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – create a mock JsonClassWriter and a map containing it
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act – set the custom map on a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.setCustomWrittenClasses(customMap);

        // Assert – the builder should be returned for chaining
        assertSame("setCustomWrittenClasses should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify the internal map was stored correctly
        WriteOptions options = builder.build();
        Field field = WriteOptions.class.getDeclaredField("customWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> storedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(options);

        assertNotNull("customWrittenClasses should not be null after setting a map", storedMap);
        assertThat(storedMap, hasEntry(String.class, mockWriter));

        // Also verify that passing null clears the custom map
        builder.setCustomWrittenClasses(null);
        WriteOptions optionsAfterNull = builder.build();
        Field fieldAfterNull = WriteOptions.class.getDeclaredField("customWrittenClasses");
        fieldAfterNull.setAccessible(true);
        Object storedAfterNull = fieldAfterNull.get(optionsAfterNull);
        assertNull("customWrittenClasses should be null after setting null", storedAfterNull);
    }
}
