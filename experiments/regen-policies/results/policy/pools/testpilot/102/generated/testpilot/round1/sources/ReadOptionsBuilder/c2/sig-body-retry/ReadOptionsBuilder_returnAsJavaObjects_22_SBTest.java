package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test that {@link ReadOptionsBuilder#returnAsJavaObjects()} correctly
 * configures the {@link ReadOptions} instance it builds.
 *
 * The original test failed because the internal field that stores the
 * return‑type is not named {@code returnType} in the current version of the
 * library.  The test now obtains the value via the public {@code getReturnType()}
 * accessor when it exists, and falls back to reflection on the possible field
 * names otherwise.
 */
public class ReadOptionsBuilder_returnAsJavaObjects_22_SBTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: call the method under test
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();

        // Assert: the builder should be returned for method‑chaining
        assertSame("returnAsJavaObjects should return the same builder instance",
                builder, returned);

        // Build the options object to inspect its internal state
        ReadOptions options = builder.build();
        assertNotNull("Built ReadOptions should not be null", options);

        // Obtain the configured return type – first try the public accessor,
        // otherwise fall back to reflection on possible field names.
        ReadOptions.ReturnType actualReturnType = null;

        // 1. Prefer the public getter if it exists
        try {
            Method getter = ReadOptions.class.getMethod("getReturnType");
            actualReturnType = (ReadOptions.ReturnType) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // 2. No public getter – try the original field name
            try {
                Field f = ReadOptions.class.getDeclaredField("returnType");
                f.setAccessible(true);
                actualReturnType = (ReadOptions.ReturnType) f.get(options);
            } catch (NoSuchFieldException ignored2) {
                // 3. Some versions renamed the field; try an alternative name
                Field f = ReadOptions.class.getDeclaredField("returnTypeEnum");
                f.setAccessible(true);
                actualReturnType = (ReadOptions.ReturnType) f.get(options);
            }
        }

        // Verify that the return type has been set to JAVA_OBJECTS
        assertEquals("Calling returnAsJavaObjects must set returnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS, actualReturnType);
    }
}
