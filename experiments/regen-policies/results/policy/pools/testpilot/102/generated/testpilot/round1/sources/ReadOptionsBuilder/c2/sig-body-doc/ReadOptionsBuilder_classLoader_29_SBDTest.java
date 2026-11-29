package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SBDTest {

    @Test
    public void testClassLoader() throws Exception {
        // ----- happy path: non‑null class loader is stored correctly -----
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // a distinct class loader instance
        ClassLoader customLoader = new URLClassLoader(new URL[0]);

        // invoke the method under test
        builder.classLoader(customLoader);

        // use reflection to reach the internal field where the loader is stored
        Object options = getPrivateField(builder, "options");
        Object converterOptions = getPrivateField(options, "converterOptions");
        ClassLoader storedLoader = (ClassLoader) getPrivateField(converterOptions, "classloader");

        assertSame("The class loader set via the builder should be stored internally",
                customLoader, storedLoader);

        // ----- error path: null argument should cause an exception -----
        try {
            builder.classLoader(null);
            fail("Expected an exception when passing null to classLoader()");
        } catch (Exception e) {
            // The library uses Convention.throwIfNull which throws IllegalArgumentException
            // (or possibly NullPointerException in older versions). Accept either.
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }

    /**
     * Helper that makes a private field accessible and returns its value.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
