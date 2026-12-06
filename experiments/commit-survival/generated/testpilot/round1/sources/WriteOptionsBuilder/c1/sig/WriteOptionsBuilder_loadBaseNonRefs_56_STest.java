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

    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static collections that hold the default non‑ref
        // filters and accessor factories.  They are cleared first so the test
        // can verify that loadBaseNonRefs() populates them correctly.
        // -----------------------------------------------------------------
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("nonReferenceFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(null);
        fieldFilters.clear();

        Field methodFiltersField = WriteOptionsBuilder.class.getDeclaredField("nonReferenceMethodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> methodFilters = (List<MethodFilter>) methodFiltersField.get(null);
        methodFilters.clear();

        Field accessorFactoriesField = WriteOptionsBuilder.class.getDeclaredField("nonReferenceAccessorFactories");
        accessorFactoriesField.setAccessible(true);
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
