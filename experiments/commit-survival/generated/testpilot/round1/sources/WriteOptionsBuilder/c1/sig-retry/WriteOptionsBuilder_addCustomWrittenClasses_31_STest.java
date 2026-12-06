package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_31_STest {

    @Test
    public void testAddCustomWrittenClasses() {
        // Arrange: create a builder and a map with a single custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act: add the custom map to the builder and build the options
        WriteOptionsBuilder returnedBuilder = builder.addCustomWrittenClasses(customMap);
        WriteOptions options = builder.build();

        // Assert: the builder returns itself for fluent usage
        assertSame("addCustomWrittenClasses should return the same builder instance", builder, returnedBuilder);

        // Assert: the resulting WriteOptions (or the builder) contains the custom writer for String.class
        // WriteOptions does not expose the map directly, but the builder does.
        Map<Class<?>, JsonWriter.JsonClassWriter> resultMap = builder.getCustomWrittenClasses();
        assertNotNull("Custom written classes map should not be null", resultMap);
        assertThat("Custom writer for String.class should be present",
                resultMap, hasEntry(equalTo(String.class), sameInstance(mockWriter)));

        // Additionally verify that the internal map is a copy (modifying the original map does not affect the builder)
        JsonWriter.JsonClassWriter anotherMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        customMap.put(Integer.class, anotherMock);
        assertFalse("Modifying the original map after adding should not affect the builder's map",
                resultMap.containsKey(Integer.class));
    }
}
