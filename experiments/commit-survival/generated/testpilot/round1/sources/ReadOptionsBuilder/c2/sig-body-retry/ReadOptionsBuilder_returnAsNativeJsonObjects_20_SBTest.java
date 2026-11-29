package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – invoke the method under test and build the options instance
        ReadOptions options = builder.returnAsNativeJsonObjects().build();

        // Assert – the options instance must not be null
        assertNotNull("ReadOptions should not be null", options);

        // Verify that the return type is set to JSON_OBJECTS via the public accessor
        assertEquals("returnAsNativeJsonObjects() should set returnType to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());
    }
}
