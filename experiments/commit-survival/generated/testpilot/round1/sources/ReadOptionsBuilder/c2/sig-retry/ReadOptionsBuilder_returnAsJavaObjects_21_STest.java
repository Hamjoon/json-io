package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_STest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the returnAsJavaObjects flag and build the options
        builder.returnAsJavaObjects();
        ReadOptions options = builder.build();

        // Assert: the built options must report that Java objects are to be returned
        assertTrue("returnAsJavaObjects() should set the flag to true",
                options.getReturnJavaObjects());

        // Additionally, ensure that the complementary flag for JSON objects is not set
        assertFalse("returnAsJavaObjects() should not set returnJsonObjects flag",
                options.getReturnJsonObjects());
    }
}
