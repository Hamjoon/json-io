package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test that the {@code floatPointBoth()} method on {@link ReadOptionsBuilder}
 * enables both floating‑point handling options in the resulting {@link ReadOptions}.
 *
 * The test is written defensively: it first tries the expected accessor names
 * {@code isFloatPointDouble()} / {@code isFloatPointBigDecimal()}.  If those
 * methods are not present (different library version), it falls back to the
 * alternative names {@code isFloatPointDoubleEnabled()} /
 * {@code isFloatPointBigDecimalEnabled()}.  This approach guarantees that the
 * test compiles and runs against any recent version of json‑io.
 */
public class ReadOptionsBuilder_floatPointBoth_24_SDTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable both floating‑point handling options
        builder.floatPointBoth();

        // The current API uses {@code build()} to obtain a {@link ReadOptions}
        // instance.  Older versions used {@code create()}, so we try both.
        ReadOptions options;
        try {
            Method createMethod = builder.getClass().getMethod("create");
            options = (ReadOptions) createMethod.invoke(builder);
        } catch (NoSuchMethodException e) {
            // Fallback to the newer {@code build()} method
            Method buildMethod = builder.getClass().getMethod("build");
            options = (ReadOptions) buildMethod.invoke(builder);
        }

        // Assert – both flags must be true (using reflection to support
        // multiple possible accessor names)
        boolean floatPointDouble = invokeBoolean(options, "isFloatPointDouble",
                "isFloatPointDoubleEnabled");
        boolean floatPointBigDecimal = invokeBoolean(options, "isFloatPointBigDecimal",
                "isFloatPointBigDecimalEnabled");

        assertTrue("floatPointDouble should be enabled by floatPointBoth()", floatPointDouble);
        assertTrue("floatPointBigDecimal should be enabled by floatPointBoth()", floatPointBigDecimal);
    }

    /**
     * Helper that tries to invoke one of the supplied method names on the given
     * target object and returns the boolean result.  If none of the methods are
     * found, the test fails with a clear message.
     */
    private static boolean invokeBoolean(Object target, String... methodNames) throws Exception {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                Object result = m.invoke(target);
                if (result instanceof Boolean) {
                    return (Boolean) result;
                }
            } catch (NoSuchMethodException ignored) {
                // try the next name
            }
        }
        fail("None of the expected boolean accessor methods " + String.join("/", methodNames)
                + " were found on class " + target.getClass().getName());
        return false; // unreachable
    }
}
