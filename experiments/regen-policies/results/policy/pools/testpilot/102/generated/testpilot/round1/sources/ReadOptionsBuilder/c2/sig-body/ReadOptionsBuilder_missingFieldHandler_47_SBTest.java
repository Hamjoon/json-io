package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Act: configure the builder with the mock handler and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.missingFieldHandler(mockHandler);
        ReadOptions options = builder.build();

        // Assert: the options contain the same handler instance we supplied
        Field field = ReadOptions.class.getDeclaredField("missingFieldHandler");
        field.setAccessible(true);
        Object actualHandler = field.get(options);
        assertSame("The missingFieldHandler should be the one set via the builder", mockHandler, actualHandler);
    }
}
