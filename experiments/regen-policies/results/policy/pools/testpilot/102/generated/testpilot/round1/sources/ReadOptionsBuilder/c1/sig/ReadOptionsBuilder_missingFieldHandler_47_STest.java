package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_missingFieldHandler_47_STest {

    @Test
    public void testMissingFieldHandler() throws Exception {
        // Arrange: create a mock MissingFieldHandler
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: configure the builder with the mock handler and build the ReadOptions
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.missingFieldHandler(mockHandler);
        // The builder creates a ReadOptions instance via the create() method
        ReadOptions options = builder.create();

        // Assert: the handler stored inside ReadOptions is the same instance we supplied
        // Use reflection to avoid depending on a specific getter name
        Field handlerField = ReadOptions.class.getDeclaredField("missingFieldHandler");
        handlerField.setAccessible(true);
        Object storedHandler = handlerField.get(options);

        assertSame("The MissingFieldHandler set in the builder should be stored unchanged in ReadOptions",
                mockHandler, storedHandler);
    }
}
