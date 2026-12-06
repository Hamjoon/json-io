package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_36_SDTest {

    /** Simple class used as a key for the custom writer map. */
    private static class DummyClass {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a mock writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        builder.addCustomWrittenClass(DummyClass.class, mockWriter);
        WriteOptions options = builder.build();

        JsonWriter jsonWriter = new JsonWriter(options);
        DummyClass dummy = new DummyClass();

        // Act: write an instance of DummyClass – this should trigger the custom writer
        jsonWriter.write(dummy);

        // Assert: the custom writer was invoked exactly once with the expected arguments
        Mockito.verify(mockWriter, Mockito.times(1))
               .write(Mockito.eq(jsonWriter), Mockito.eq(dummy), Mockito.anyMap());
    }
}
