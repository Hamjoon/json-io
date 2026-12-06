package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SDTest {

    /**
     * Utility that tries to invoke one of the supplied method names on the given {@link ReadOptions}
     * instance and returns the boolean result. The first method that exists and can be invoked is used.
     *
     * @param options    the {@link ReadOptions} instance
     * @param methodNames possible method names that return a {@code boolean}
     * @return the boolean value returned by the first matching method
     * @throws AssertionError if none of the supplied method names exist on the class
     */
    private static boolean getBooleanFlag(ReadOptions options, String... methodNames) {
        Class<?> clazz = options.getClass();
        for (String name : methodNames) {
            try {
                Method m = clazz.getMethod(name);
                Object result = m.invoke(options);
                if (result instanceof Boolean) {
                    return (Boolean) result;
                }
            } catch (NoSuchMethodException ignored) {
                // try the next name
            } catch (Exception e) {
                throw new AssertionError("Failed to invoke method '" + name + "' on " + clazz, e);
            }
        }
        throw new AssertionError("None of the expected boolean getter methods " +
                java.util.Arrays.toString(methodNames) + " exist on " + clazz);
    }

    @Test
    public void testFloatPointBoth() {
        // Verify the default state (no floating‑point handling enabled)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();

        assertFalse("By default floatPointDouble should be disabled",
                getBooleanFlag(defaultOptions,
                        "isFloatPointDouble",
                        "isFloatPointDoubleEnabled",
                        "getFloatPointDouble"));

        assertFalse("By default floatPointBigDecimal should be disabled",
                getBooleanFlag(defaultOptions,
                        "isFloatPointBigDecimal",
                        "isFloatPointBigDecimalEnabled",
                        "getFloatPointBigDecimal"));

        // Enable both floating‑point handling modes
        ReadOptions bothOptions = new ReadOptionsBuilder()
                .floatPointBoth()
                .build();

        // Both flags must be true after calling floatPointBoth()
        assertTrue("floatPointDouble should be enabled after floatPointBoth()",
                getBooleanFlag(bothOptions,
                        "isFloatPointDouble",
                        "isFloatPointDoubleEnabled",
                        "getFloatPointDouble"));

        assertTrue("floatPointBigDecimal should be enabled after floatPointBoth()",
                getBooleanFlag(bothOptions,
                        "isFloatPointBigDecimal",
                        "isFloatPointBigDecimalEnabled",
                        "getFloatPointBigDecimal"));
    }
}
