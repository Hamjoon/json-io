package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build with custom options
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .failOnUnknownType(false);

        ReadOptions opts = builder.build();
        assertNotNull("ReadOptions should not be null", opts);

        // Verify that the options reflect the builder configuration via reflection
        // returnAsJsonObjects flag
        Field jsonObjectsField = opts.getClass().getDeclaredField("returnAsJsonObjects");
        jsonObjectsField.setAccessible(true);
        Object jsonObjectsValue = jsonObjectsField.get(opts);
        assertTrue("returnAsJsonObjects should be true", Boolean.TRUE.equals(jsonObjectsValue));

        // failOnUnknownType flag
        Field failOnUnknownField = opts.getClass().getDeclaredField("failOnUnknownType");
        failOnUnknownField.setAccessible(true);
        Object failOnUnknownValue = failOnUnknownField.get(opts);
        assertFalse("failOnUnknownType should be false", Boolean.TRUE.equals(failOnUnknownValue));

        // Ensure that calling build again produces a new instance (builder is reusable)
        ReadOptions opts2 = builder.build();
        assertNotSame("Each build() call should produce a distinct ReadOptions instance", opts, opts2);
    }
}
