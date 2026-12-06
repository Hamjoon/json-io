package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_STest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        List<Class<?>> initial = Arrays.asList(String.class, Integer.class);
        builder.replaceNotCustomReaderClasses(initial);

        // Verify that the internal collection matches the initial list
        Set<Class<?>> internal = getNotCustomReaderClasses(builder);
        assertEquals(new HashSet<>(initial), internal);

        // Replace with a new collection
        List<Class<?>> replacement = Arrays.asList(Double.class, Long.class);
        builder.replaceNotCustomReaderClasses(replacement);

        // Verify that the internal collection now matches the replacement list
        Set<Class<?>> internalAfterReplace = getNotCustomReaderClasses(builder);
        assertEquals(new HashSet<>(replacement), internalAfterReplace);

        // Ensure that the old classes are no longer present
        assertFalse(internalAfterReplace.contains(String.class));
        assertFalse(internalAfterReplace.contains(Integer.class));
    }

    /**
     * Uses reflection to obtain the private field that stores the
     * "not custom reader classes" collection inside ReadOptionsBuilder.
     * The exact field name may differ between library versions, so we locate
     * it by looking for a {@code Set} field whose name contains
     * {@code "notCustomReader"} (case‑insensitive).
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomReaderClasses(ReadOptionsBuilder builder) throws Exception {
        for (Field field : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(field.getType())
                && field.getName().toLowerCase().contains("notcustomreader")) {
                field.setAccessible(true);
                Object value = field.get(builder);
                return value == null ? Collections.emptySet() : (Set<Class<?>>) value;
            }
        }
        // If we cannot locate the field, fail the test with a clear message.
        throw new NoSuchFieldException(
                "Unable to locate the Set field that holds the not‑custom‑reader classes in ReadOptionsBuilder");
    }
}
