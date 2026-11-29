package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – build the default options (before calling returnAsJavaObjects)
        ReadOptions defaultOptions = builder.build();

        // Assert – the default return mode should NOT be JAVA_OBJECTS
        assertNotEquals(ReadOptions.ReturnMode.JAVA_OBJECTS, defaultOptions.getReturnMode(),
                "Default return mode should not be JAVA_OBJECTS");

        // Act – configure the builder to return Java objects and rebuild
        builder.returnAsJavaObjects();
        ReadOptions javaObjectOptions = builder.build();

        // Assert – the return mode is now set to JAVA_OBJECTS
        assertEquals(ReadOptions.ReturnMode.JAVA_OBJECTS, javaObjectOptions.getReturnMode(),
                "returnAsJavaObjects() should set the return mode to JAVA_OBJECTS");
    }
}
