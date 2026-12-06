package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoAlways()} correctly configures the
 * {@link WriteOptions} instance to always include type information.
 *
 * The test is written using reflection so that it works with multiple versions of the
 * json‑io library where the builder creation method or the {@code TypeInfo} API may have
 * changed (e.g. {@code builder()}, {@code newBuilder()}, or a public constructor).
 */
public class WriteOptionsBuilder_showTypeInfoAlways_21_SDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain a WriteOptionsBuilder instance (any of the possible ways)
        // --------------------------------------------------------------------
        Object builder;
        try {
            // most recent versions expose a static builder() method
            Method m = WriteOptionsBuilder.class.getMethod("builder");
            builder = m.invoke(null);
        } catch (NoSuchMethodException e1) {
            try {
                // older versions may expose a static newBuilder() method
                Method m = WriteOptionsBuilder.class.getMethod("newBuilder");
                builder = m.invoke(null);
            } catch (NoSuchMethodException e2) {
                // fallback: use a public no‑arg constructor
                Constructor<WriteOptionsBuilder> ctor = WriteOptionsBuilder.class.getDeclaredConstructor();
                ctor.setAccessible(true);
                builder = ctor.newInstance();
            }
        }

        // --------------------------------------------------------------------
        // 2. Enable the "always show type info" option
        // --------------------------------------------------------------------
        Method showAlways = WriteOptionsBuilder.class.getMethod("showTypeInfoAlways");
        showAlways.invoke(builder);

        // --------------------------------------------------------------------
        // 3. Build the immutable WriteOptions object
        // --------------------------------------------------------------------
        Method build = WriteOptionsBuilder.class.getMethod("build");
        Object options = build.invoke(builder);
        assertNotNull("WriteOptions instance should not be null", options);

        // --------------------------------------------------------------------
        // 4. Retrieve the configured TypeInfo value (via reflection)
        // --------------------------------------------------------------------
        Object typeInfo;
        try {
            // Preferred: a public getter
            Method getTypeInfo = options.getClass().getMethod("getTypeInfo");
            typeInfo = getTypeInfo.invoke(options);
        } catch (NoSuchMethodException e) {
            // Fallback: direct field access
            try {
                java.lang.reflect.Field f = options.getClass().getDeclaredField("typeInfo");
                f.setAccessible(true);
                typeInfo = f.get(options);
            } catch (NoSuchFieldException ex) {
                throw new AssertionError("Unable to locate type‑info configuration on WriteOptions", ex);
            }
        }

        assertNotNull("TypeInfo should be set", typeInfo);
        // The enum's name should be ALWAYS
        assertEquals("ALWAYS", typeInfo.toString());
    }
}
