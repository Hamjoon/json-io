package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SUTest {

    @Test
    public void testBuild() throws Exception {
        // ----- default options -----
        ReadOptions defaultOpts = new ReadOptionsBuilder().build();
        assertNotNull("ReadOptions should not be null", defaultOpts);
        Class<?> roClass = defaultOpts.getClass();

        // Use the public accessor methods rather than private fields
        Method failOnUnknownMethod = roClass.getMethod("isFailOnUnknownType");
        Method returnAsJsonObjectsMethod = roClass.getMethod("isReturnAsJsonObjects");

        assertTrue("Default failOnUnknownType should be true",
                (Boolean) failOnUnknownMethod.invoke(defaultOpts));

        assertFalse("Default returnAsJsonObjects should be false",
                (Boolean) returnAsJsonObjectsMethod.invoke(defaultOpts));

        // ----- customized options -----
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .returnAsJsonObjects();

        ReadOptions customOpts = builder.build();
        assertNotNull("Custom ReadOptions should not be null", customOpts);

        // Verify that the custom settings are reflected in the built object
        assertFalse("failOnUnknownType should be false after builder configuration",
                (Boolean) failOnUnknownMethod.invoke(customOpts));

        assertTrue("returnAsJsonObjects should be true after builder configuration",
                (Boolean) returnAsJsonObjectsMethod.invoke(customOpts));
    }
}
