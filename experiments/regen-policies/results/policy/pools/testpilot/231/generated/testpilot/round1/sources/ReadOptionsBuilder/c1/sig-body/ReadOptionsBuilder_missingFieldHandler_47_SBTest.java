package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_missingFieldHandler_47_SBTest {

    @Test
    public void testMissingFieldHandler() throws Exception {
        // Arrange: create a mock MissingFieldHandler
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: set the handler via the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedBuilder = builder.missingFieldHandler(mockHandler);
        Object readOptions = builder.build();   // the concrete type is ReadOptions, but we keep it generic

        // Assert: the builder returns itself (fluent API)
        assertSame("missingFieldHandler should return the same builder instance", builder, returnedBuilder);

        // Assert: the handler is stored inside the built options
        Field field = readOptions.getClass().getDeclaredField("missingFieldHandler");
        field.setAccessible(true);
        Object storedHandler = field.get(readOptions);
        assertSame("The stored MissingFieldHandler should be the one supplied to the builder", mockHandler, storedHandler);
    }
}
