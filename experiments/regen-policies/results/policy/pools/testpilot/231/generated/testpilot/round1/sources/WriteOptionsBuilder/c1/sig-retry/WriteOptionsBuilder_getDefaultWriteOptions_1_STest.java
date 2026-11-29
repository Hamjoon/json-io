package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_STest {

    @Test
    public void testGetDefaultWriteOptions() throws Exception {
        // Obtain the default WriteOptions instance
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull("Default WriteOptions should not be null", defaultOpts);

        // Verify that a second call returns a distinct instance (no shared mutable state)
        WriteOptions secondOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotSame("Each call should return a new WriteOptions instance", defaultOpts, secondOpts);

        // ----- Accessor factories -------------------------------------------------
        List<AccessorFactory> accessorFactories = getPrivateField(defaultOpts, "accessorFactories");
        assertNotNull("Accessor factories list should not be null", accessorFactories);
        // Expect the standard Get/Is method factories to be present
        assertThat("GetMethodAccessorFactory should be present",
                accessorFactories, Matchers.hasItem(Matchers.instanceOf(GetMethodAccessorFactory.class)));
        assertThat("IsMethodAccessorFactory should be present",
                accessorFactories, Matchers.hasItem(Matchers.instanceOf(IsMethodAccessorFactory.class)));

        // ----- Field filters -------------------------------------------------------
        List<FieldFilter> fieldFilters = getPrivateField(defaultOpts, "fieldFilters");
        assertNotNull("Field filters list should not be null", fieldFilters);
        // The default filters should include Enum and Static field filters
        assertThat("EnumFieldFilter should be present",
                fieldFilters, Matchers.hasItem(Matchers.instanceOf(EnumFieldFilter.class)));
        assertThat("StaticFieldFilter should be present",
                fieldFilters, Matchers.hasItem(Matchers.instanceOf(StaticFieldFilter.class)));

        // ----- Method filter --------------------------------------------------------
        MethodFilter methodFilter = getPrivateField(defaultOpts, "methodFilter");
        assertNotNull("Method filter should not be null", methodFilter);
        assertThat("Default method filter should be an instance of DefaultMethodFilter",
                methodFilter, Matchers.instanceOf(DefaultMethodFilter.class));
    }

    /**
     * Utility to read a private field from an object via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @param <T>       the expected type of the field value
     * @return the field value
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }
}
