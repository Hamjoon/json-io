package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.hasItem;

/**
 * Tests for {@link WriteOptionsBuilder#loadBaseNonRefs()}.
 */
public class WriteOptionsBuilder_loadBaseNonRefs_56_STest {

    /**
     * Helper that tries a list of possible field names and returns the first one that exists.
     */
    private static Field findField(Class<?> clazz, String... possibleNames) throws NoSuchFieldException {
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        // If we get here none of the names matched – throw the exception for the first name
        throw new NoSuchFieldException("None of the field names " + String.join(", ", possibleNames) + " exist in " + clazz);
    }

    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static collections that hold the default non‑ref
        // filters and accessor factories.  They are cleared first so the test
        // can verify that loadBaseNonRefs() populates them correctly.
        // -----------------------------------------------------------------
        // The actual field names differ between library versions (camelCase vs
        // UPPER_SNAKE_CASE).  We try both possibilities.
        Field fieldFiltersField = findField(WriteOptionsBuilder.class,
                "nonReferenceFilters", "NON_REFERENCE_FILTERS");
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(null);
        fieldFilters.clear();

        Field methodFiltersField = findField(WriteOptionsBuilder.class,
                "nonReferenceMethodFilters", "NON_REFERENCE_METHOD_FILTERS");
        @SuppressWarnings("unchecked")
        List<MethodFilter> methodFilters = (List<MethodFilter>) methodFiltersField.get(null);
        methodFilters.clear();

        Field accessorFactoriesField = findField(WriteOptionsBuilder.class,
                "nonReferenceAccessorFactories", "NON_REFERENCE_ACCESSOR_FACTORIES");
        @SuppressWarnings("unchecked")
        List<AccessorFactory> accessorFactories = (List<AccessorFactory>) accessorFactoriesField.get(null);
        accessorFactories.clear();

        // -----------------------------------------------------------------
        // Execute the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.loadBaseNonRefs();

        // -----------------------------------------------------------------
        // Verify that the expected default implementations have been added.
        // -----------------------------------------------------------------
        assertThat("EnumFieldFilter should be registered",
                fieldFilters, hasItem(instanceOf(EnumFieldFilter.class)));
        assertThat("StaticFieldFilter should be registered",
                fieldFilters, hasItem(instanceOf(StaticFieldFilter.class)));

        assertThat("DefaultMethodFilter should be registered",
                methodFilters, hasItem(instanceOf(DefaultMethodFilter.class)));
        assertThat("NamedMethodFilter should be registered",
                methodFilters, hasItem(instanceOf(NamedMethodFilter.class)));

        assertThat("GetMethodAccessorFactory should be registered",
                accessorFactories, hasItem(instanceOf(GetMethodAccessorFactory.class)));
        assertThat("IsMethodAccessorFactory should be registered",
                accessorFactories, hasItem(instanceOf(IsMethodAccessorFactory.class)));
    }
}
