package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests that {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}
 * correctly registers a writer that is invoked during serialization.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_STest {

    @Test
    public void testAddPermanentWriter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple class for which we will register a custom writer
        class Dummy {}

        // a Mockito mock of the JsonClassWriter interface
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // ----- act -----------------------------------------------------------
        // register the mock writer as a permanent writer for Dummy
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, mockWriter);

        // trigger serialization – the mock writer should be called
        // use the overload that accepts a WriteOptions instance (default options)
        JsonWriter.objectToJson(new Dummy(), WriteOptionsBuilder.build());

        // ----- assert ---------------------------------------------------------
        // verify that the writer's write method was invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1))
                .write(Mockito.any(JsonWriter.class),
                       Mockito.any(Object.class),
                       Mockito.<JsonWriter.JsonClassWriterMap>any());
    }
}
