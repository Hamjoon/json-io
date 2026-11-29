package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests the permanent registration of a class to the Not‑Custom read list via
 * {@link ReadOptionsBuilder#addPermanentNotCustomReadClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SDTest {

    /** Simple dummy class used for the test. */
    public static class Dummy {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Ensure a clean state – remove the test class if it was previously added.
        clearPermanentNotCustomReadClass(Dummy.class);

        // Register the Dummy class permanently.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);

        // Build a fresh ReadOptions instance – it should contain the Dummy class.
        ReadOptions options = new ReadOptionsBuilder().build();

        // Access the internal Set<Class<?>> that holds the not‑custom read classes.
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the Dummy class is present.
        assertThat("Dummy class should be in the not‑custom read set", notCustomSet,
                Matchers.hasItem(Dummy.class));

        // Clean up – remove the Dummy class from the permanent list so other tests are unaffected.
        clearPermanentNotCustomReadClass(Dummy.class);
    }

    /**
     * Removes a class from the static permanent not‑custom read set inside {@link ReadOptionsBuilder}.
     * This method uses reflection because the builder does not expose a public API for removal.
     *
     * @param clazz the class to remove
     */
    private static void clearPermanentNotCustomReadClass(Class<?> clazz) throws Exception {
        try {
            Field permanentField = ReadOptionsBuilder.class.getDeclaredField("permanentNotCustomReadClasses");
            permanentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> permanentSet = (Set<Class<?>>) permanentField.get(null);
            permanentSet.remove(clazz);
        } catch (NoSuchFieldException ignored) {
            // If the internal field name changes, the test will fail naturally – no silent ignore.
            throw;
        }
    }
}
