package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default options twice and verify they are the same instance (singleton behaviour)
        WriteOptions default1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions default2 = WriteOptionsBuilder.getDefaultWriteOptions();

        assertNotNull("Default WriteOptions should not be null", default1);
        assertSame("Subsequent calls should return the same WriteOptions instance", default1, default2);

        // Verify accessor factories contain the expected defaults
        assertThat("Accessor factories should contain GetMethodAccessorFactory",
                default1.getAccessorFactories(),
                Matchers.hasItem(Matchers.instanceOf(GetMethodAccessorFactory.class)));

        assertThat("Accessor factories should contain IsMethodAccessorFactory",
                default1.getAccessorFactories(),
                Matchers.hasItem(Matchers.instanceOf(IsMethodAccessorFactory.class)));

        // Verify field filters contain the expected defaults
        assertThat("Field filters should contain EnumFieldFilter",
                default1.getFieldFilters(),
                Matchers.hasItem(Matchers.instanceOf(EnumFieldFilter.class)));

        assertThat("Field filters should contain StaticFieldFilter",
                default1.getFieldFilters(),
                Matchers.hasItem(Matchers.instanceOf(StaticFieldFilter.class)));

        // Verify method filters contain the expected defaults
        assertThat("Method filters should contain DefaultMethodFilter",
                default1.getMethodFilters(),
                Matchers.hasItem(Matchers.instanceOf(DefaultMethodFilter.class)));
    }
}
