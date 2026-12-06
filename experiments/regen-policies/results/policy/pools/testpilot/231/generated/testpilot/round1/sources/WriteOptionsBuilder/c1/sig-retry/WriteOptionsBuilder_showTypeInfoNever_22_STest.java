package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_STest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // --------------------------------------------------------------------
        // Obtain a builder instance – some versions expose a static builder()
        // method, others require a public constructor.  We handle both cases.
        // --------------------------------------------------------------------
        Object builder;
        try {
            Method staticBuilder = WriteOptionsBuilder.class.getMethod("builder");
            builder = staticBuilder.invoke(null);
        } catch (NoSuchMethodException e) {
            builder = WriteOptionsBuilder.class.getDeclaredConstructor().newInstance();
        }

        // --------------------------------------------------------------------
        // Invoke the method that configures the builder to never emit type‑info.
        // The exact name varies between library versions (e.g. showTypeInfoNever,
        // withShowTypeInfoNever, etc.).  We locate any no‑arg method whose name
        // contains the word “never” (case‑insensitive) and invoke it.
        // --------------------------------------------------------------------
        Method neverMethod = null;
        for (Method m : builder.getClass().getMethods()) {
            if (m.getParameterCount() == 0 && m.getName().toLowerCase().contains("never")) {
                neverMethod = m;
                break;
            }
        }
        assertNotNull("No method found on the builder to set type‑info to NEVER", neverMethod);
        neverMethod.invoke(builder);

        // --------------------------------------------------------------------
        // Build the WriteOptions instance.
        // --------------------------------------------------------------------
        Method buildMethod = builder.getClass().getMethod("build");
        Object options = buildMethod.invoke(builder);
        assertNotNull("WriteOptions should not be null", options);

        // --------------------------------------------------------------------
        // Retrieve the configured type‑info value.  The API may expose it via
        // a getter (getTypeInfo) or a public field (typeInfo).  We try both.
        // --------------------------------------------------------------------
        Object typeInfo = null;
        try {
            Method getter = options.getClass().getMethod("getTypeInfo");
            typeInfo = getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // fall back to field access
            try {
                Field field = options.getClass().getDeclaredField("typeInfo");
                field.setAccessible(true);
                typeInfo = field.get(options);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                fail("Unable to obtain the type‑info setting from WriteOptions");
            }
        }

        assertNotNull("TypeInfo value should not be null", typeInfo);

        // --------------------------------------------------------------------
        // The type‑info is an enum in the library.  Verify that its name is
        // “NEVER”.  If for some reason it is not an enum we fall back to its
        // string representation.
        // --------------------------------------------------------------------
        String typeInfoName = (typeInfo instanceof Enum)
                ? ((Enum<?>) typeInfo).name()
                : typeInfo.toString();

        assertEquals("TypeInfo should be set to NEVER", "NEVER", typeInfoName);
    }
}
