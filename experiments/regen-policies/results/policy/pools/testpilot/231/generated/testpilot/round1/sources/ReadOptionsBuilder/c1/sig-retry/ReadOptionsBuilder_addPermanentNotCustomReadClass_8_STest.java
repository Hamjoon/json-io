package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_STest {

    // A simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add the Dummy class as a permanent not‑custom‑read class and build the options
        builder.addPermanentNotCustomReadClass(Dummy.class);
        ReadOptions options = builder.build();

        // Assert: the options must contain the Dummy class in its permanent‑not‑custom‑read set
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to obtain the set of permanent not‑custom‑read classes,
        // because the exact getter name may vary between library versions.
        Set<Class<?>> permanentSet = null;
        try {
            Method getter = options.getClass().getMethod("getPermanentNotCustomReadClasses");
            //noinspection unchecked
            permanentSet = (Set<Class<?>>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // Fallback to an alternative method name used in older versions
            Method getter = options.getClass().getMethod("getPermanentNotCustomReadClassSet");
            //noinspection unchecked
            permanentSet = (Set<Class<?>>) getter.invoke(options);
        }

        assertNotNull("Permanent not‑custom‑read class set should be initialized", permanentSet);
        assertTrue("Dummy class should be registered as permanent not‑custom‑read",
                permanentSet.contains(Dummy.class));
    }
}
