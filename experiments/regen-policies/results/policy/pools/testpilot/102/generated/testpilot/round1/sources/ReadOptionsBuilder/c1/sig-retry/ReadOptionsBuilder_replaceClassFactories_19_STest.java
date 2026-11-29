package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_STest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Create a builder with the default factories
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Capture the default factories size for later comparison
        ReadOptions defaultOptions = builder.build();
        Map<?, ?> defaultFactories = (Map<?, ?>) getPrivateField(defaultOptions, "classFactories");
        int defaultSize = defaultFactories.size();

        // Prepare a new factories map containing a single mocked factory
        Map<Class<?>, JsonReader.ClassFactory> newFactories = new HashMap<>();
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        newFactories.put(String.class, mockFactory);

        // Replace the factories in the builder
        builder.replaceClassFactories(newFactories);

        // Build the options after replacement and inspect the internal map
        ReadOptions replacedOptions = builder.build();
        Map<?, ?> replacedFactories = (Map<?, ?>) getPrivateField(replacedOptions, "classFactories");

        // Verify that the map now contains exactly our entry and nothing else
        assertEquals("Factory map should contain exactly one entry after replacement", 1, replacedFactories.size());
        assertSame("The factory associated with String.class should be the mock we supplied",
                mockFactory, replacedFactories.get(String.class));

        // Ensure that the default factories have indeed been cleared/replaced
        assertNotEquals("The size of the factories map should have changed after replacement",
                defaultSize, replacedFactories.size());
    }

    /**
     * Utility method to read a private field via reflection.
     * <p>
     * The original test expected a field named {@code classFactories}.  In some
     * versions of json‑io the field has a different name (e.g. {@code classFactoryMap}).
     * This helper first tries the supplied name; if that fails it falls back to
     * searching for the first {@link Map} field in the class hierarchy.
     *
     * @param target the object from which to read the field
     * @param name   the expected name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Class<?> clazz = target.getClass();

        // First, try the exact name that the test supplies.
        try {
            Field field = clazz.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (NoSuchFieldException ignored) {
            // continue to fallback logic
        }

        // If the exact name is not present, look for any Map field (most likely the factories map).
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    return field.get(target);
                }
            }
            clazz = clazz.getSuperclass();
        }

        // If we still haven't found anything, re‑throw a clear exception.
        throw new NoSuchFieldException(
                "Unable to locate a field named '" + name + "' or any Map field in class hierarchy of " + target.getClass());
    }
}
