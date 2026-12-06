package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the static {@code getDefaultWriteOptions()} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_STest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default options
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();

        // Basic sanity checks
        assertNotNull("Default WriteOptions should not be null", defaultOptions);

        // Verify a few of the documented default behaviours.
        // The WriteOptions class exposes its configuration via public fields.
        assertTrue("writeRoot should be true by default", defaultOptions.writeRoot);
        assertTrue("writeClassName should be true by default", defaultOptions.writeClassName);
        assertTrue("writeEnumUsingName should be true by default", defaultOptions.writeEnumUsingName);

        // Verify the default factories / filters are of the expected concrete types
        AccessorFactory accessorFactory = defaultOptions.accessorFactory;
        assertNotNull("AccessorFactory should be set", accessorFactory);
        assertThat("Default AccessorFactory should be GetMethodAccessorFactory",
                accessorFactory, instanceOf(GetMethodAccessorFactory.class));

        FieldFilter fieldFilter = defaultOptions.fieldFilter;
        assertNotNull("FieldFilter should be set", fieldFilter);
        // The concrete type may be a composite; we only assert it implements FieldFilter
        assertThat("FieldFilter should implement FieldFilter interface", fieldFilter, instanceOf(FieldFilter.class));

        Object methodFilter = defaultOptions.methodFilter;
        assertNotNull("MethodFilter should be set", methodFilter);
        assertThat("Default MethodFilter should be DefaultMethodFilter",
                methodFilter, instanceOf(DefaultMethodFilter.class));

        // Ensure that calling the method again returns an equal but distinct instance
        WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotSame("Two calls should return distinct WriteOptions instances", defaultOptions, secondCall);
        assertEquals("Two default WriteOptions instances should be equal", defaultOptions, secondCall);
    }
}
