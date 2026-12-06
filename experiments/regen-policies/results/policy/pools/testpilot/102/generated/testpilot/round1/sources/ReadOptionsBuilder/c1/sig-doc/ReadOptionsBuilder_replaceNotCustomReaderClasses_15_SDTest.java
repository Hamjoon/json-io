package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder with the default configuration
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Add a class to the existing not‑custom list (if the API provides such a method)
        // This step ensures that the previous content is really replaced.
        // The method addNotCustomReaderClass is present in json‑io; if it is not, this line is harmless.
        try {
            builder.getClass()
                   .getMethod("addNotCustomReaderClass", Class.class)
                   .invoke(builder, Throwable.class);
        } catch (NoSuchMethodException ignored) {
            // The builder does not expose an add method – the test will still be valid.
        }

        // Prepare a new collection of classes to replace the existing list
        Collection<Class<?>> replacement = Arrays.asList(String.class, Integer.class, Double.class);

        // Invoke the method under test
        builder.replaceNotCustomReaderClasses(replacement);

        // Use reflection to obtain the internal collection that stores the not‑custom classes.
        // The field name in json‑io is "notCustomReaderClasses". If the name changes, the test will
        // fail, which is appropriate because the contract of the builder is broken.
        Field field = builder.getClass().getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        Object raw = field.get(builder);
        assertNotNull("Internal not‑custom class collection should not be null", raw);
        assertTrue("Internal collection should be a Collection", raw instanceof Collection);

        @SuppressWarnings("unchecked")
        Collection<Class<?>> stored = (Collection<Class<?>>) raw;

        // Verify that the stored collection contains exactly the replacement classes,
        // and that any previously added class (e.g., Throwable) is no longer present.
        Set<Class<?>> expected = new HashSet<>(replacement);
        Set<Class<?>> actual = new HashSet<>(stored);
        assertEquals("The not‑custom class collection should be replaced with the new collection",
                     expected, actual);
        assertFalse("Previously added class should have been removed after replacement",
                    actual.contains(Throwable.class));
    }
}
