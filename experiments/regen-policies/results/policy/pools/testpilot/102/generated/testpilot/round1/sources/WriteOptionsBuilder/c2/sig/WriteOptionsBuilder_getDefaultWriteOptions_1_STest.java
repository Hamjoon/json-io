package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_STest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice
        WriteOptions opt1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions opt2 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object must not be null
        assertNotNull("Default WriteOptions should not be null", opt1);

        // The default instance should be a singleton (same reference on each call)
        assertSame("Default WriteOptions should be the same instance on repeated calls", opt1, opt2);

        // Verify that the default method filter is the standard DefaultMethodFilter
        assertThat("Default method filter should be an instance of DefaultMethodFilter",
                opt1.getMethodFilter(), Matchers.instanceOf(DefaultMethodFilter.class));

        // Verify that the default accessor factory is the GetMethodAccessorFactory
        AccessorFactory accessorFactory = opt1.getAccessorFactory();
        assertNotNull("AccessorFactory should not be null", accessorFactory);
        assertThat("Default accessor factory should be an instance of GetMethodAccessorFactory",
                accessorFactory, Matchers.instanceOf(GetMethodAccessorFactory.class));

        // The default field filter is expected to be null (no filtering applied)
        assertNull("Default field filter should be null (no filtering)", opt1.getFieldFilter());
    }
}
