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

    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static collections that hold the non‑reference
        // field and method filters.  The names of these fields are taken from
        // the json‑io source (WriteOptionsBuilder) and are accessed via
        // reflection so the test does not depend on package‑private access.
        // -----------------------------------------------------------------
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("nonRefFieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> fieldFilters = (List<Object>) fieldFiltersField.get(null);

        Field methodFiltersField = WriteOptionsBuilder.class.getDeclaredField("nonRefMethodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> methodFilters = (List<Object>) methodFiltersField.get(null);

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
        assertEquals("Unexpected number of field filters added", beforeFieldSize + expectedFieldGrowth, afterFirstCallFieldSize);
        assertEquals("Unexpected number of method filters added", beforeMethodSize + expectedMethodGrowth, afterFirstCallMethodSize);
    }
}
