package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addExcludedField_40_SDTest {

    // Simple POJO used for testing
    public static class Sample {
        public String keepMe;
        public String excludeMe;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Build a WriteOptionsBuilder and add an excluded field for Sample.class
        // The current version of WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addExcludedField(Sample.class, "excludeMe");

        // Use reflection to obtain the private 'excludedFields' map inside the builder
        Field excludedMapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(builder);

        // Verify that the map contains an entry for Sample.class
        assertThat("Excluded map should contain the Sample class", excludedMap, hasKey(Sample.class));

        // Verify that the set for Sample.class contains exactly the field we added
        Set<String> fields = excludedMap.get(Sample.class);
        assertNotNull("Field set for Sample should not be null", fields);
        assertThat("Field set should contain the excluded field name", fields, hasItem("excludeMe"));
        assertThat("Field set should contain only one entry", fields, hasSize(1));

        // Add another excluded field for the same class and verify the set grows
        builder.addExcludedField(Sample.class, "keepMe");
        // Re‑read the map (the same instance is mutated)
        fields = excludedMap.get(Sample.class);
        assertThat("Field set should now contain both excluded fields", fields, containsInAnyOrder("excludeMe", "keepMe"));
        assertThat("Field set size should be 2 after adding a second field", fields, hasSize(2));
    }
}
