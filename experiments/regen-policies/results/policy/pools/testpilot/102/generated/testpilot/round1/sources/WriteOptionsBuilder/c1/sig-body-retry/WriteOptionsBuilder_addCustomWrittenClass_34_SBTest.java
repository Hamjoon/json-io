package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.collection.IsMapContaining.hasEntry;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_34_SBTest {

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a dummy class + mock writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy {}

        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act: add the custom writer for the dummy class
        builder.addCustomWrittenClass(Dummy.class, mockWriter);

        // Build the WriteOptions instance (the method is called build() in the library)
        Object writeOptions = builder.build();   // type is com.cedarsoftware.io.WriteOptions

        // Use reflection to obtain the private map that stores custom writers
        Field mapField = writeOptions.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(writeOptions);

        // Assert: the map contains the entry we added (it may also contain defaults)
        assertThat("The custom writer map should contain the Dummy class entry",
                customMap, hasEntry(is(Dummy.class), sameInstance(mockWriter)));
    }
}
