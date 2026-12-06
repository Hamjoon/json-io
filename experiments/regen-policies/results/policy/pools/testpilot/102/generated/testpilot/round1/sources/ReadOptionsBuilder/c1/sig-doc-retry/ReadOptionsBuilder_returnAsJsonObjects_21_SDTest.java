package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the returnAsJsonObjects flag
        builder.returnAsJsonObjects();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the flag should be true.
        // Use reflection to stay compatible with different library versions
        boolean flag = false;
        try {
            Method getter = options.getClass().getMethod("isReturnAsJsonObjects");
            flag = (Boolean) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            // Fallback to an alternative method name that some versions expose
            Method getter = options.getClass().getMethod("isReturnJsonObjects");
            flag = (Boolean) getter.invoke(options);
        }

        assertTrue("The returnAsJsonObjects flag must be true after invoking returnAsJsonObjects()", flag);
    }
}
