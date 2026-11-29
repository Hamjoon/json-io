package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClass_36_SBDTest {

    // Simple dummy class to use as a key in the custom writer map
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter mockWriter =
                (JsonWriter.JsonClassWriter) Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(Dummy.class, mockWriter);

        // Assert that the builder is returned for chaining
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private WriteOptions field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection again to get the private map that stores custom writers
        Field mapField = options.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);

        // Verify that the map contains the entry we added
        assertTrue("customWrittenClasses map should contain the Dummy class", customMap.containsKey(Dummy.class));
        assertSame("The stored writer should be the same mock instance that was added",
                mockWriter, customMap.get(Dummy.class));
    }
}
