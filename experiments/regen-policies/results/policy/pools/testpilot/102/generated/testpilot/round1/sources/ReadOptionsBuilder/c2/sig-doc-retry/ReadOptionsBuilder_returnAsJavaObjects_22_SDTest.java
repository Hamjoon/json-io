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

        // Assert – the default should NOT be configured to return Java objects
        assertFalse("Default options should not return Java objects",
                defaultOptions.isReturnAsJavaObjects());

        // Act – configure the builder to return Java objects and rebuild
        builder.returnAsJavaObjects();
        ReadOptions javaObjectOptions = builder.build();

        // Assert – the option is now set to return Java objects
        assertTrue("returnAsJavaObjects() should enable returning Java objects",
                javaObjectOptions.isReturnAsJavaObjects());
    }
}
