package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.returnAsJsonObjects();

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("returnAsJsonObjects should return the same builder instance", builder, returned);

        // Build the ReadOptions instance from the builder
        ReadOptions options = builder.build();

        // Assert 2: the built options object is not null
        assertNotNull("The built ReadOptions object should not be null", options);

        // Assert 3: the return type has been set to JSON_OBJECTS
        assertEquals("returnAsJsonObjects should set returnType to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());
    }
}
