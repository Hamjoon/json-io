package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_40_SBDTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map of excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(String.class, Arrays.asList("value", "hash"));
        excludedMap.put(Integer.class, new HashSet<>(Collections.singletonList("intValue")));

        // Act – add the map to the builder
        WriteOptionsBuilder returned = builder.addExcludedFields(excludedMap);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addExcludedFields should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores the excluded fields
        Field internalMapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) internalMapField.get(builder);

        // The internal map must contain exactly the entries we added
        assertEquals("Internal excluded fields map should have the same size as the supplied map",
                excludedMap.size(), internalMap.size());

        // Verify each entry – collections may be stored as a Set internally, so compare as Sets
        for (Map.Entry<Class<?>, Collection<String>> entry : excludedMap.entrySet()) {
            assertTrue("Internal map should contain key " + entry.getKey(),
                    internalMap.containsKey(entry.getKey()));
            Collection<String> expected = entry.getValue();
            Collection<String> actual = internalMap.get(entry.getKey());

            // Normalise both to Sets for order‑independent comparison
            assertEquals("Excluded field collection for " + entry.getKey() + " does not match",
                    new HashSet<>(expected), new HashSet<>(actual));
        }

        // Defensive copy – modifying the original map after the call must not affect the builder
        excludedMap.put(Long.class, Collections.singletonList("longValue"));
        assertFalse("Builder's internal map must not be affected by later changes to the source map",
                internalMap.containsKey(Long.class));
    }
}
