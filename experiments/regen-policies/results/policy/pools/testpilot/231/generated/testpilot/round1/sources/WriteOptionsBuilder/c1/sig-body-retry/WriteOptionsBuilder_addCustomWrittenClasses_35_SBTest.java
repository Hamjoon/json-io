package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_35_SBTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a mock JsonClassWriter and a map containing it
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act – add the custom map to a fresh builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClasses(customMap);
        Object writeOptions = builder.build(); // returns com.cedarsoftware.io.WriteOptions

        // Assert – the internal customWrittenClasses map contains the entry we added
        // The field is private, so we reach in via reflection
        Field customField = writeOptions.getClass().getDeclaredField("customWrittenClasses");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customField.get(writeOptions);

        assertNotNull("customWrittenClasses map should not be null", internalMap);
        assertThat(internalMap, hasEntry(equalTo(String.class), sameInstance(mockWriter)));

        // Also verify that adding a second map merges correctly
        JsonWriter.JsonClassWriter secondMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = Collections.singletonMap(Integer.class, secondMock);
        builder.addCustomWrittenClasses(secondMap);
        Object writeOptions2 = builder.build();

        Field customField2 = writeOptions2.getClass().getDeclaredField("customWrittenClasses");
        customField2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap2 =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customField2.get(writeOptions2);

        assertThat(internalMap2, allOf(
                hasEntry(equalTo(String.class), sameInstance(mockWriter)),
                hasEntry(equalTo(Integer.class), sameInstance(secondMock))
        ));
    }
}
