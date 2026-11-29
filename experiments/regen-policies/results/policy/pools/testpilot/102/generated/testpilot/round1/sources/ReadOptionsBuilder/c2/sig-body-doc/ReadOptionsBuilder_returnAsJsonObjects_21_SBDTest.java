package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options
        ReadOptions options = builder.returnAsJsonObjects().build();

        // Assert: the return type should be JSON_OBJECTS
        assertEquals("Return type should be JSON_OBJECTS after calling returnAsJsonObjects()",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());

        // Additionally verify that the builder method returns the same builder instance for chaining
        ReadOptionsBuilder sameBuilder = builder.returnAsJsonObjects();
        assertSame("returnAsJsonObjects() should return the same builder instance for chaining",
                builder, sameBuilder);
    }
}
