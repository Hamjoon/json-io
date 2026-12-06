package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addPermanentExcludedField_4_SBDTest {

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Sample class used only for the test – the actual fields are irrelevant.
        class Sample {
            public String secret;
            public String visible;
        }

        // Access the private static map that stores permanent excluded field names.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> baseExcludedMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for this test run.
        baseExcludedMap.remove(Sample.class);

        // Add a permanent excluded field.
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "secret");

        // Verify that the map now contains an entry for Sample with the expected field name.
        Set<String> excluded = baseExcludedMap.get(Sample.class);
        assertNotNull("The excluded set for Sample should not be null after adding a field", excluded);
        assertTrue("The excluded set should contain the field name 'secret'", excluded.contains("secret"));

        // Add a second field and verify both are present.
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "visible");
        excluded = baseExcludedMap.get(Sample.class);
        assertEquals("The excluded set should contain exactly two field names", 2, excluded.size());
        assertThat("The excluded set should contain both 'secret' and 'visible'",
                excluded, Matchers.containsInAnyOrder("secret", "visible"));

        // Clean up to avoid side‑effects on other tests.
        baseExcludedMap.remove(Sample.class);
    }
}
