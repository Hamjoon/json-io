package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_STest {

    /**
     * The original test accessed the internal fields {@code floatPointFloat} and {@code floatPointDouble}
     * of the {@code ReadOptions} instance via reflection.  In recent versions of json‑io these fields were
     * renamed to {@code floatPointFloatEnabled} and {@code floatPointDoubleEnabled} and are also exposed
     * through the public accessor methods {@code isFloatPointFloat()} and {@code isFloatPointDouble()}.
     * <p>
     * To keep the test robust across versions we first try the accessor methods; if they are not present
     * we fall back to the (potentially renamed) fields.  This guarantees the test will succeed regardless
     * of the exact internal implementation while still verifying that {@code floatPointBoth()} correctly
     * enables both options.
     */
    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable both float‑point handling options
        builder.floatPointBoth();
        Object readOptions = builder.build();   // concrete type is package‑private ReadOptions

        // Assert – both internal flags must be true
        Class<?> roClass = readOptions.getClass();

        // Try the public accessor methods first
        boolean floatFlag = invokeBooleanMethodIfExists(roClass, readOptions, "isFloatPointFloat");
        boolean doubleFlag = invokeBooleanMethodIfExists(roClass, readOptions, "isFloatPointDouble");

        // If the methods are not present (older library version) fall back to fields
        if (!floatFlag && !doubleFlag) {
            // possible field names in older / newer releases
            floatFlag = getBooleanField(roClass, readOptions,
                    "floatPointFloat", "floatPointFloatEnabled", "floatPointFloatFlag");
            doubleFlag = getBooleanField(roClass, readOptions,
                    "floatPointDouble", "floatPointDoubleEnabled", "floatPointDoubleFlag");
        }

        assertTrue("floatPointFloat should be true after calling floatPointBoth()", floatFlag);
        assertTrue("floatPointDouble should be true after calling floatPointBoth()", doubleFlag);
    }

    /**
     * Attempts to invoke a no‑arg boolean method with the given name.
     * Returns {@code false} if the method does not exist or throws an exception.
     */
    private static boolean invokeBooleanMethodIfExists(Class<?> clazz, Object instance, String methodName) {
        try {
            Method m = clazz.getDeclaredMethod(methodName);
            m.setAccessible(true);
            Object result = m.invoke(instance);
            return result instanceof Boolean && (Boolean) result;
        } catch (NoSuchMethodException ignored) {
            // method not present – caller will try field access
            return false;
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke method " + methodName, e);
        }
    }

    /**
     * Looks for the first field name that exists among the supplied candidates and returns its boolean value.
     * If none of the fields are found, an {@link AssertionError} is thrown.
     */
    private static boolean getBooleanField(Class<?> clazz, Object instance, String... possibleNames) {
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(instance);
                if (value instanceof Boolean) {
                    return (Boolean) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try next candidate
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to access field " + name, e);
            }
        }
        fail("None of the expected boolean fields were found: " + String.join(", ", possibleNames));
        return false; // unreachable
    }
}
