package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_SBDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options
        ReadOptions options = builder.returnAsJavaObjects().build();

        // Assert: the returned options must not be null and must have the correct return type
        assertNotNull("ReadOptions should not be null after building", options);
        assertEquals("Return type should be set to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS,
                options.getReturnType());
    }
}
