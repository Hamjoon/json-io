package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable native JSON object return type and build the options
        ReadOptions options = builder.returnAsNativeJsonObjects().build();

        // Assert: the return type should be JSON_OBJECTS
        ReadOptions.ReturnType actual = options.getReturnType();
        assertEquals("Return type should be JSON_OBJECTS after calling returnAsNativeJsonObjects()",
                     ReadOptions.ReturnType.JSON_OBJECTS, actual);
    }
}
