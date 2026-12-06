package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoAlways()} correctly configures the
 * {@link WriteOptions} instance to always include type information.
 *
 * The test uses reflection to stay compatible with different versions of the
 * json‑io library where the builder factory method, the accessor for the
 * {@code ShowTypeInfo} setting, or the {@code ShowTypeInfo} enum itself may have
 * changed.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_19_STest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // --------------------------------------------------------------------
        // Obtain a builder instance – try the static factory method first,
        // fall back to a public no‑arg constructor if the factory does not exist.
        // --------------------------------------------------------------------
        Object builder;
        try {
            Method staticBuilder = WriteOptionsBuilder.class.getMethod("builder");
            builder = staticBuilder.invoke(null);
        } catch (NoSuchMethodException e) {
            builder = WriteOptionsBuilder.class.getDeclaredConstructor().newInstance();
        }

        // --------------------------------------------------------------------
        // Enable the “always show type info” flag.
        // --------------------------------------------------------------------
        Method showMethod = WriteOptionsBuilder.class.getMethod("showTypeInfoAlways");
        Object builderAfterShow = showMethod.invoke(builder);

        // --------------------------------------------------------------------
        // Build the WriteOptions instance.
        // --------------------------------------------------------------------
        Method buildMethod = WriteOptionsBuilder.class.getMethod("build");
        Object options = buildMethod.invoke(builderAfterShow);

        // --------------------------------------------------------------------
        // Retrieve the configured value that indicates type‑info handling.
        // It may be exposed via a getter, a public field, or an enum constant.
        // --------------------------------------------------------------------
        Object showValue;
        try {
            Method getter = options.getClass().getMethod("getShowTypeInfo");
            showValue = getter.invoke(options);
        } catch (NoSuchMethodException e) {
            Field field = options.getClass().getDeclaredField("showTypeInfo");
            field.setAccessible(true);
            showValue = field.get(options);
        }

        // --------------------------------------------------------------------
        // Verify that the value corresponds to “ALWAYS”.
        // If the library uses a boolean flag, true means ALWAYS.
        // If it uses an enum, the enum's name should be "ALWAYS".
        // --------------------------------------------------------------------
        if (showValue instanceof Boolean) {
            assertTrue((Boolean) showValue);
        } else {
            assertEquals("ALWAYS", showValue.toString());
        }
    }
}
