package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test for WriteOptionsBuilder#addCustomWrittenClass.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_32_SBTest {

    // Simple POJO used for the test
    public static class Dummy {
        public int value = 42;
        public Dummy() {}
        public Dummy(int v) { this.value = v; }
    }

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a custom writer that emits a known JSON fragment
        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                writer.write("{\"customWritten\":true}");
            }
        };

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add the custom writer and build the options
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(Dummy.class, customWriter);
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // Build the WriteOptions instance
        WriteOptions writeOptions = builder.build();

        // Verify internal map via reflection
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object internalOptions = optionsField.get(builder);
        assertSame("Internal options should be the same object returned by build()", writeOptions, internalOptions);

        Field mapField = WriteOptions.class.getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(writeOptions);
        assertNotNull("customWrittenClasses map must not be null", map);
        assertTrue("Map must contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("Map must contain the exact custom writer instance", customWriter, map.get(Dummy.class));

        // Serialize a Dummy instance using the options – the custom writer should be invoked
        Dummy dummy = new Dummy(7);
        String json = JsonWriter.objectToJson(dummy, writeOptions);
        assertThat("JSON output should contain the custom fragment", json,
                Matchers.containsString("\"customWritten\":true"));
        // Ensure the default field representation is NOT present (i.e., the custom writer replaced it)
        assertThat("Default field representation should not appear", json,
                Matchers.not(Matchers.containsString("value")));
    }
}
