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

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClass_34_STest {

    /** Simple POJO used for the custom‑writer test. */
    public static class Dummy {
        public int value = 42;
    }

    @Test
    public void testAddCustomWrittenClass() throws IOException {
        // Arrange – create a builder and register a custom writer for Dummy
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) throws IOException {
                // The custom writer ignores the actual object and writes a fixed JSON fragment
                writer.write("{\"customWritten\":true}");
            }
        };

        builder.addCustomWrittenClass(Dummy.class, customWriter);
        WriteOptions options = builder.build();

        // Act – serialize a Dummy instance using the options that contain the custom writer
        Dummy dummy = new Dummy();
        StringWriter sw = new StringWriter();
        JsonWriter.objectToJson(dummy, sw, options);
        String json = sw.toString();

        // Assert – the output must be exactly what the custom writer emitted
        assertEquals("{\"customWritten\":true}", json);
    }
}
