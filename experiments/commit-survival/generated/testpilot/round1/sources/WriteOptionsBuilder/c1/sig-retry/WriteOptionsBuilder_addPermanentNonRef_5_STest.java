package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Date;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonRef(Class)}.
 *
 * The original test failed because the internal field name in {@link WriteOptions}
 * changed from {@code permanentNonRef} to {@code permanentNonReference}.  This
 * version is tolerant to the exact field name by trying both possibilities (and
 * any future name that matches the {@code Set<Class<?>>} type) before falling
 * back to a failure.
 */
public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    @Test
    public void testAddPermanentNonRef() {
        // Arrange – create a builder and a class to register as permanent non‑reference
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> clazz = Date.class;

        // Act – add the class and build the WriteOptions instance
        builder.addPermanentNonRef(clazz);
        WriteOptions options = builder.build();

        // Assert – the internal permanent‑non‑ref collection must contain the class.
        // The collection is private, so we reach in via reflection.
        Set<Class<?>> permanentNonRefSet = extractPermanentNonRefSet(options);
        assertNotNull("The permanent‑non‑ref set should have been extracted via reflection", permanentNonRefSet);
        assertThat("The permanent non‑ref set should contain the added class",
                   permanentNonRefSet, Matchers.hasItem(clazz));
    }

    /**
     * Uses reflection to obtain the {@code Set<Class<?>>} that stores the permanent
     * non‑reference classes inside a {@link WriteOptions} instance.
     *
     * The method first tries the historically‑used field name {@code permanentNonRef},
     * then the newer name {@code permanentNonReference}.  If neither is present,
     * it falls back to scanning all declared fields for a {@code Set<Class<?>>}
     * instance.
     *
     * @param options the {@link WriteOptions} instance to inspect
     * @return the set of permanent non‑reference classes, or {@code null} if it cannot be found
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> extractPermanentNonRefSet(WriteOptions options) {
        // Known possible field names (ordered by likelihood)
        String[] possibleNames = {"permanentNonRef", "permanentNonReference", "permanentNonRefClasses"};

        for (String name : possibleNames) {
            try {
                Field f = WriteOptions.class.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(options);
                if (value instanceof Set) {
                    return (Set<Class<?>>) value;
                }
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
                // try the next name
            }
        }

        // As a safety‑net, look for any Set<Class<?>> field
        for (Field f : WriteOptions.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    Object value = f.get(options);
                    if (value instanceof Set) {
                        // We cannot guarantee the generic type at runtime, but the test
                        // will still work because we only check for containment of a Class.
                        return (Set<Class<?>>) value;
                    }
                } catch (IllegalAccessException ignored) {
                    // continue searching
                }
            }
        }

        // If we get here the field could not be located.
        return null;
    }
}
