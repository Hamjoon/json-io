package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_37_SBTest {

    // Simple POJO used only for its Class object in the test
    public static class Dummy {
        public String a;
        public int b;
    }

    @Test
    public void testAddIncludedFields() {
        // Arrange – create a builder and a map with two classes and field collections
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> input = new HashMap<>();
        input.put(Dummy.class, Arrays.asList("a", "b"));
        input.put(String.class, Collections.singletonList("value")); // String is just a placeholder

        // Act – invoke the method under test
        builder.addIncludedFields(input);

        // Assert – use the public accessor (if present) to read the stored map.
        // If the accessor does not exist, fall back to reflection on the first
        // Map‑typed field we can find (this makes the test robust against
        // internal name changes).
        Map<Class<?>, Collection<String>> internalMap = getIncludedFieldsMap(builder);

        assertNotNull("Internal map must not be null", internalMap);
        assertThat("Map should contain exactly the two classes we added",
                internalMap.keySet(), containsInAnyOrder(Dummy.class, String.class));

        // Verify the collections for each class
        Collection<String> dummyFields = internalMap.get(Dummy.class);
        assertNotNull("Dummy entry must have a collection", dummyFields);
        assertThat(dummyFields, containsInAnyOrder("a", "b"));

        Collection<String> stringFields = internalMap.get(String.class);
        assertNotNull("String entry must have a collection", stringFields);
        assertThat(stringFields, contains("value"));
    }

    /**
     * Retrieves the map that stores the included field names from a {@link WriteOptionsBuilder}
     * instance.  The method first tries to call a public {@code getIncludedFields()} accessor.
     * If that accessor does not exist (different library version), it falls back to reflection
     * and returns the first field of type {@code Map<Class<?>, Collection<String>>}.
     *
     * @param builder the builder instance under test
     * @return the internal map of included field names
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Collection<String>> getIncludedFieldsMap(WriteOptionsBuilder builder) {
        // 1️⃣ Try the public accessor (present in newer versions)
        try {
            return (Map<Class<?>, Collection<String>>) builder.getClass()
                    .getMethod("getIncludedFields")
                    .invoke(builder);
        } catch (Exception ignored) {
            // accessor not present – continue to reflection fallback
        }

        // 2️⃣ Reflection fallback – locate the first field of the expected generic type
        for (java.lang.reflect.Field f : builder.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Additional sanity check: ensure the generic types match (best‑effort)
                // We cannot reliably check generic parameters at runtime, so we accept any Map.
                f.setAccessible(true);
                try {
                    return (Map<Class<?>, Collection<String>>) f.get(builder);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Unable to access internal map of WriteOptionsBuilder", e);
                }
            }
        }

        throw new IllegalStateException("Could not locate the included fields map in WriteOptionsBuilder");
    }
}
