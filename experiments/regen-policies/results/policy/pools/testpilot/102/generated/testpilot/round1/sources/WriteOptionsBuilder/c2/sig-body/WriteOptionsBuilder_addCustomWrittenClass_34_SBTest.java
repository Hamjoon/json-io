package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_34_SBTest {

    // Simple dummy class used as a key in the custom writer map
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter<Dummy> mockWriter = (JsonWriter.JsonClassWriter<Dummy>) Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(Dummy.class, mockWriter);

        // Assert that the fluent API returns the same builder instance
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores custom writers
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter<?>> customMap = (Map<Class<?>, JsonWriter.JsonClassWriter<?>>) mapField.get(options);

        // Verify that the map contains the expected entry
        assertThat("customWrittenClasses map should contain the Dummy class", customMap, hasKey(Dummy.class));
        assertThat("customWrittenClasses map should contain the supplied writer for Dummy",
                customMap.get(Dummy.class), sameInstance(mockWriter));
    }
}
