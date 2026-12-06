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

    /**
     * Helper that extracts the internal collection that stores the “not‑custom” reader classes.
     * The implementation of {@link ReadOptionsBuilder} has changed over time:
     * <ul>
     *   <li>In older versions the collection lived directly in the builder under the name
     *       {@code notCustomReaderClasses}.</li>
     *   <li>In newer versions the builder delegates to an internal {@code ReadOptions}
     *       instance (field name {@code options}) which holds the collection.</li>
     * </ul>
     * This method hides those details and always returns the collection (or throws an
     * informative exception if the expected structure cannot be found).
     */
    @SuppressWarnings("unchecked")
    private static Collection<Class<?>> getNotCustomReaderClasses(ReadOptionsBuilder builder) throws Exception {
        // 1️⃣ Try the field that used to exist directly on the builder.
        try {
            Field direct = builder.getClass().getDeclaredField("notCustomReaderClasses");
            direct.setAccessible(true);
            Object raw = direct.get(builder);
            if (raw instanceof Collection) {
                return (Collection<Class<?>>) raw;
            }
        } catch (NoSuchFieldException ignored) {
            // continue – the field is not present in the current version
        }

        // 2️⃣ Look for an internal ReadOptions instance (field name “options” is used in the
        //    current json‑io source). Then fetch the collection from that object.
        Field optionsField = builder.getClass().getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);
        if (readOptions == null) {
            throw new IllegalStateException("ReadOptionsBuilder.options is null");
        }

        // The collection inside ReadOptions is still called “notCustomReaderClasses”.
        Field inner = readOptions.getClass().getDeclaredField("notCustomReaderClasses");
        inner.setAccessible(true);
        Object raw = inner.get(readOptions);
        if (raw instanceof Collection) {
            return (Collection<Class<?>>) raw;
        }

        throw new IllegalStateException("Unable to locate the not‑custom reader class collection");
    }

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // ----------------------------------------------------------------------
        // 1️⃣ Build a default builder
        // ----------------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // ----------------------------------------------------------------------
        // 2️⃣ (Optional) add a class to the existing collection – this works
        //    for both historic and current APIs. If the method does not exist,
        //    the test continues without failing.
        // ----------------------------------------------------------------------
        try {
            builder.getClass()
                   .getMethod("addNotCustomReaderClass", Class.class)
                   .invoke(builder, Throwable.class);
        } catch (NoSuchMethodException ignored) {
            // The builder does not expose an add method – the test will still be valid.
        }

        // ----------------------------------------------------------------------
        // 3️⃣ Prepare a replacement collection and invoke the method under test
        // ----------------------------------------------------------------------
        Collection<Class<?>> replacement = Arrays.asList(String.class, Integer.class, Double.class);
        builder.replaceNotCustomReaderClasses(replacement);

        // ----------------------------------------------------------------------
        // 4️⃣ Retrieve the internal collection via reflection (robust to version changes)
        // ----------------------------------------------------------------------
        Collection<Class<?>> stored = getNotCustomReaderClasses(builder);
        assertNotNull("Internal not‑custom class collection should not be null", stored);
        assertTrue("Internal collection should be a Collection", stored instanceof Collection);

        // ----------------------------------------------------------------------
        // 5️⃣ Verify that the collection now contains exactly the replacement classes
        // ----------------------------------------------------------------------
        Set<Class<?>> expected = new HashSet<>(replacement);
        Set<Class<?>> actual   = new HashSet<>(stored);

        assertEquals(
                "The not‑custom class collection should be replaced with the new collection",
                expected,
                actual);

        // ----------------------------------------------------------------------
        // 6️⃣ Ensure that any previously added class (Throwable) is no longer present
        // ----------------------------------------------------------------------
        assertFalse(
                "Previously added class should have been removed after replacement",
                actual.contains(Throwable.class));
    }
}
