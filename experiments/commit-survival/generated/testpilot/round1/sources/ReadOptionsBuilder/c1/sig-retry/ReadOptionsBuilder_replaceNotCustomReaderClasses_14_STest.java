package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_STest {

    /**
     * The original test accessed a private field named {@code notCustomReaderClasses}
     * directly on {@link ReadOptionsBuilder}.  In the current version of JSON‑IO that
     * field lives inside the immutable {@link ReadOptions} instance produced by the
     * builder, not on the builder itself.  The test has therefore been rewritten to
     * obtain the {@code ReadOptions} object via {@code builder.build()} and then
     * inspect the same field via reflection on that object.
     */
    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First replacement – a collection with two classes
        List<Class<?>> first = Arrays.asList(String.class, java.util.List.class);
        builder.replaceNotCustomReaderClasses(first);

        // Build the options and read the internal collection via reflection
        ReadOptions options = builder.build();
        Set<Class<?>> internalSet = getNotCustomReaderClassesFrom(options);

        // Verify that the internal set matches the first collection
        assertEquals("Internal set should contain exactly the two classes from the first call",
                2, internalSet.size());
        assertTrue(internalSet.contains(String.class));
        assertTrue(internalSet.contains(java.util.List.class));

        // Second replacement – a collection with a single different class
        List<Class<?>> second = Collections.singletonList(Integer.class);
        builder.replaceNotCustomReaderClasses(second);

        // Build again and re‑read the internal collection after the second call
        ReadOptions optionsAfterSecond = builder.build();
        Set<Class<?>> internalSetAfterSecond = getNotCustomReaderClassesFrom(optionsAfterSecond);

        // Verify that the previous entries have been replaced
        assertEquals("Internal set should now contain exactly one class after replacement",
                1, internalSetAfterSecond.size());
        assertTrue("Internal set should contain Integer.class after replacement",
                internalSetAfterSecond.contains(Integer.class));
        assertFalse("Internal set should no longer contain String.class after replacement",
                internalSetAfterSecond.contains(String.class));
        assertFalse("Internal set should no longer contain List.class after replacement",
                internalSetAfterSecond.contains(java.util.List.class));
    }

    /**
     * Helper that uses reflection to obtain the {@code notCustomReaderClasses}
     * field from a {@link ReadOptions} instance.  The field is private and
     * implementation‑specific, but its name has remained stable across
     * JSON‑IO releases.
     *
     * @param options the {@code ReadOptions} instance produced by the builder
     * @return the mutable {@code Set} holding the classes
     * @throws Exception if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomReaderClassesFrom(ReadOptions options) throws Exception {
        Field field = ReadOptions.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
