package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_loadBaseNonRefs_56_STest {

    /**
     * Helper that obtains a static {@code List} field from {@link WriteOptionsBuilder}
     * using a set of possible field names. The json‑io library has changed the
     * field names across versions (e.g. {@code nonRefFieldFilters},
     * {@code NON_REF_FIELD_FILTERS}), so this method tries each candidate until
     * one is found.
     *
     * @param possibleNames possible field names in order of preference
     * @return the {@code List} instance stored in the static field
     * @throws Exception if none of the names match a field of type {@code List}
     */
    @SuppressWarnings("unchecked")
    private static List<Object> getStaticListField(String... possibleNames) throws Exception {
        for (String name : possibleNames) {
            try {
                Field f = WriteOptionsBuilder.class.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(null);
                if (value instanceof List) {
                    return (List<Object>) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next candidate
            }
        }
        throw new NoSuchFieldException(
                "None of the candidate field names " + String.join(", ", possibleNames) +
                " exist in WriteOptionsBuilder");
    }

    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static collections that hold the non‑reference
        // field and method filters.  The names of these fields differ between
        // library versions, so we try both the camel‑case and the constant‑case
        // variants.
        // -----------------------------------------------------------------
        List<Object> fieldFilters = getStaticListField(
                "nonRefFieldFilters", "NON_REF_FIELD_FILTERS");

        List<Object> methodFilters = getStaticListField(
                "nonRefMethodFilters", "NON_REF_METHOD_FILTERS");

        // Capture the size before invoking the method – the builder may have been
        // initialized earlier by other tests, so we only care about the delta.
        int beforeFieldSize = fieldFilters.size();
        int beforeMethodSize = methodFilters.size();

        // -----------------------------------------------------------------
        // Call the method under test.  It should add the default non‑reference
        // filters (EnumFieldFilter, StaticFieldFilter, DefaultMethodFilter,
        // NamedMethodFilter) if they are not already present.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.loadBaseNonRefs();

        // -----------------------------------------------------------------
        // Verify that the expected filter types are now present.
        // -----------------------------------------------------------------
        boolean hasEnumFilter = fieldFilters.stream()
                .anyMatch(f -> f instanceof EnumFieldFilter);
        boolean hasStaticFilter = fieldFilters.stream()
                .anyMatch(f -> f instanceof StaticFieldFilter);

        boolean hasDefaultMethodFilter = methodFilters.stream()
                .anyMatch(m -> m instanceof DefaultMethodFilter);
        boolean hasNamedMethodFilter = methodFilters.stream()
                .anyMatch(m -> m instanceof NamedMethodFilter);

        assertTrue("EnumFieldFilter should be registered as a non‑ref field filter", hasEnumFilter);
        assertTrue("StaticFieldFilter should be registered as a non‑ref field filter", hasStaticFilter);
        assertTrue("DefaultMethodFilter should be registered as a non‑ref method filter", hasDefaultMethodFilter);
        assertTrue("NamedMethodFilter should be registered as a non‑ref method filter", hasNamedMethodFilter);

        // -----------------------------------------------------------------
        // The method should be idempotent – calling it a second time must not
        // add duplicate entries.  Verify that the collection sizes have not
        // increased beyond the first addition.
        // -----------------------------------------------------------------
        int afterFirstCallFieldSize = fieldFilters.size();
        int afterFirstCallMethodSize = methodFilters.size();

        WriteOptionsBuilder.loadBaseNonRefs(); // second invocation

        assertEquals("Field filter collection size should remain unchanged after second call",
                afterFirstCallFieldSize, fieldFilters.size());
        assertEquals("Method filter collection size should remain unchanged after second call",
                afterFirstCallMethodSize, methodFilters.size());

        // Also ensure that the size grew exactly by the number of new filters
        // (if they were not already present) compared to the original size.
        int expectedFieldGrowth = (hasEnumFilter ? 0 : 1) + (hasStaticFilter ? 0 : 1);
        int expectedMethodGrowth = (hasDefaultMethodFilter ? 0 : 1) + (hasNamedMethodFilter ? 0 : 1);
        assertEquals("Unexpected number of field filters added",
                beforeFieldSize + expectedFieldGrowth, afterFirstCallFieldSize);
        assertEquals("Unexpected number of method filters added",
                beforeMethodSize + expectedMethodGrowth, afterFirstCallMethodSize);
    }
}
