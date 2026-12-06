package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class WriteOptionsBuilder_addCustomWrittenClass_34_STest {

    /** Simple POJO used for the custom‑writer test. */
    public static class MyClass {
        public int value = 42;
    }

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange – create a builder and a mock custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter customWriter = mock(JsonWriter.JsonClassWriter.class);

        // Register the custom writer for MyClass
        builder.addCustomWrittenClass(MyClass.class, customWriter);
        WriteOptions options = builder.build();

        // Instance to be serialized
        MyClass instance = new MyClass();

        // Act – serialize the instance using the built options
        StringWriter sw = new StringWriter();
        JsonWriter.objectToJson(instance, sw, options);   // JsonWriter writes to the supplied Writer

        // Assert – the custom writer should have been invoked exactly once
        verify(customWriter, times(1))
                .write(eq(instance), anyBoolean(), any(Writer.class), any(WriterContext.class));
    }
}
