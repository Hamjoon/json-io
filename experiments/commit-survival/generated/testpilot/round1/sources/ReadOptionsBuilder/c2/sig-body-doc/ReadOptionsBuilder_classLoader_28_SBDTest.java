package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_classLoader_28_SBDTest {

    @Test
    public void testClassLoader() {
        // ----- non‑null class loader should be stored correctly -----
        ClassLoader customLoader = new URLClassLoader(new URL[0]);
        ReadOptions readOptions = new ReadOptionsBuilder()
                .classLoader(customLoader)
                .build();

        try {
            // ReadOptions has a private field "converterOptions"
            Field convOptsField = readOptions.getClass().getDeclaredField("converterOptions");
            convOptsField.setAccessible(true);
            Object converterOptions = convOptsField.get(readOptions);

            // ConverterOptions has a private field "classloader"
            Field loaderField = converterOptions.getClass().getDeclaredField("classloader");
            loaderField.setAccessible(true);
            Object storedLoader = loaderField.get(converterOptions);

            assertSame("The class loader set via the builder must be stored in the options",
                    customLoader, storedLoader);
        } catch (Exception e) {
            fail("Reflection failed while verifying stored class loader: " + e);
        }

        // ----- null class loader should cause an exception -----
        try {
            new ReadOptionsBuilder().classLoader(null);
            fail("Expected an IllegalArgumentException (or NullPointerException) when passing null");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // expected – the builder validates the argument
        }
    }
}
