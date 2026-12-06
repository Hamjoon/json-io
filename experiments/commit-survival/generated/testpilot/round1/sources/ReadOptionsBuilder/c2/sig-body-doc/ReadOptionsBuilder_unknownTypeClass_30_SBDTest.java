package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_30_SBDTest {

    @Test
    public void testUnknownTypeClass() throws Exception {
        // Create a fresh builder – the unknown type class should be null initially.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Object optsBefore = invokeBuild(builder);
        assertNull("unknownTypeClass should be null before it is set", getUnknownTypeClass(optsBefore));

        // Set a concrete class and verify that the built options contain it.
        builder.unknownTypeClass(LinkedHashMap.class);
        Object optsAfterSet = invokeBuild(builder);
        assertEquals("unknownTypeClass should be the class that was set",
                LinkedHashMap.class, getUnknownTypeClass(optsAfterSet));

        // Reset to null and verify that the field is cleared again.
        builder.unknownTypeClass(null);
        Object optsAfterReset = invokeBuild(builder);
        assertNull("unknownTypeClass should be null after being reset to null",
                getUnknownTypeClass(optsAfterReset));
    }

    /**
     * Calls the (package‑private) build method on the builder via reflection.
     * The actual method name in json‑io is {@code build()}, but we keep the
     * reflection call generic in case the implementation changes.
     */
    private static Object invokeBuild(ReadOptionsBuilder builder) throws Exception {
        // The builder class has a public build() method that returns a ReadOptions instance.
        // If the method is not public we still access it via reflection.
        try {
            return builder.getClass().getMethod("build").invoke(builder);
        } catch (NoSuchMethodException e) {
            // Fallback to a method named "create" which some older versions expose.
            return builder.getClass().getMethod("create").invoke(builder);
        }
    }

    /**
     * Retrieves the value of the private field {@code unknownTypeClass} from the
     * ReadOptions instance using reflection.
     */
    private static Class<?> getUnknownTypeClass(Object readOptions) throws Exception {
        Field f = readOptions.getClass().getDeclaredField("unknownTypeClass");
        f.setAccessible(true);
        return (Class<?>) f.get(readOptions);
    }
}
