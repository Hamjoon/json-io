package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.Writer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class WriteOptionsBuilder_addCustomWrittenClass_34_SDTest {

    // a simple POJO used for the test
    public static class Dummy {
        public String value = "original";
    }

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // arrange – create a mock JsonClassWriter that will be invoked for Dummy.class
        JsonClassWriter mockWriter = mock(JsonClassWriter.class);

        // make the mock write a known JSON fragment when invoked
        doAnswer(invocation -> {
            // arguments: (Object value, boolean isArray, Writer writer, WriterContext ctx)
            Writer writer = invocation.getArgument(2);
            writer.write("{\"custom\":\"written\"}");
            return null;
        }).when(mockWriter).write(any(), anyBoolean(), any(Writer.class), any(WriterContext.class));

        // build WriteOptions with the custom writer registered for Dummy.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClass(Dummy.class, mockWriter);
        WriteOptions options = builder.build();

        // act – serialize a Dummy instance using the options that contain the custom writer
        Dummy dummy = new Dummy();
        String json = JsonWriter.objectToJson(dummy, options);

        // assert – the mock writer should have been called exactly once
        verify(mockWriter, times(1)).write(eq(dummy), eq(false), any(Writer.class), any(WriterContext.class));

        // and the resulting JSON should be exactly what the mock writer emitted
        assertEquals("{\"custom\":\"written\"}", json);
    }
}
