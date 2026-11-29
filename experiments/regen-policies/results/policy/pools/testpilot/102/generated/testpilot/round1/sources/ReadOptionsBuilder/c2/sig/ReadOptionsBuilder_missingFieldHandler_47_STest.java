package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_missingFieldHandler_47_STest {

    @Test
    public void testMissingFieldHandler() throws Exception {
        // Arrange: create a mock MissingFieldHandler
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);

        // Act: build ReadOptions with the mock handler
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.missingFieldHandler(mockHandler);
        ReadOptions options = builder.build();

        // Assert: the handler stored inside ReadOptions is the same instance we supplied
        Field field = ReadOptions.class.getDeclaredField("missingFieldHandler");
        field.setAccessible(true);
        Object storedHandler = field.get(options);
        assertSame("The MissingFieldHandler set via the builder should be stored unchanged",
                mockHandler, storedHandler);
    }
}
