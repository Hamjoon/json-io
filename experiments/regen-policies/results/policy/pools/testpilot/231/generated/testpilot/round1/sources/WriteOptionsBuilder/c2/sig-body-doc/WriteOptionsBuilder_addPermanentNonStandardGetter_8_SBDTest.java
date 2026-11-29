package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBDTest {

    // Simple class used only for testing the registration of a non‑standard getter.
    private static class TestBean {
        // No real implementation needed.
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the private static map that stores the permanent non‑standard getters.
        // --------------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the test class.
        baseMap.remove(TestBean.class);

        // --------------------------------------------------------------------
        // 2. Register a non‑standard getter.
        // --------------------------------------------------------------------
        String fieldName = "dummyField";
        String methodName = "dummyMethod";

        WriteOptionsBuilder.addPermanentNonStandardGetter(TestBean.class, fieldName, methodName);

        // --------------------------------------------------------------------
        // 3. Verify that the map now contains the expected entry.
        // --------------------------------------------------------------------
        assertTrue("Base map should contain an entry for TestBean", baseMap.containsKey(TestBean.class));

        Map<String, String> inner = baseMap.get(TestBean.class);
        assertNotNull("Inner map for TestBean must not be null", inner);
        assertThat(inner, hasEntry(fieldName, methodName));

        // --------------------------------------------------------------------
        // 4. Register a second field for the same class and verify accumulation.
        // --------------------------------------------------------------------
        String secondField = "anotherField";
        String secondMethod = "anotherMethod";

        WriteOptionsBuilder.addPermanentNonStandardGetter(TestBean.class, secondField, secondMethod);

        // The inner map should now contain both entries.
        assertThat(inner, allOf(
                hasEntry(fieldName, methodName),
                hasEntry(secondField, secondMethod)
        ));

        // --------------------------------------------------------------------
        // 5. Clean up – remove the test entry so other tests are not affected.
        // --------------------------------------------------------------------
        baseMap.remove(TestBean.class);
    }
}
