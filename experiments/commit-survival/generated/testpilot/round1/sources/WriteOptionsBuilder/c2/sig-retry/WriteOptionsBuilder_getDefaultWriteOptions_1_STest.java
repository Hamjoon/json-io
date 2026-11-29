package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Tests the {@code WriteOptionsBuilder#getDefaultWriteOptions()} method.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_STest {

    @Test
    public void testGetDefaultWriteOptions() throws Exception {
        // Obtain the default WriteOptions instance
        Object defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull("Default WriteOptions should not be null", defaultOptions);

        // Verify that a second call returns the *same* instance (the builder caches the default)
        Object secondOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame("Two calls should return the same WriteOptions object", defaultOptions, secondOptions);

        Class<?> optClass = defaultOptions.getClass();

        // ---- AccessorFactory -------------------------------------------------
        Method getAccessorFactory = optClass.getMethod("getAccessorFactory");
        Object accessorFactory = getAccessorFactory.invoke(defaultOptions);
        assertNotNull("AccessorFactory should not be null", accessorFactory);
        assertThat("Default AccessorFactory should be GetMethodAccessorFactory",
                accessorFactory, Matchers.instanceOf(GetMethodAccessorFactory.class));

        // ---- FieldFilter -----------------------------------------------------
        Method getFieldFilter = optClass.getMethod("getFieldFilter");
        Object fieldFilter = getFieldFilter.invoke(defaultOptions);
        assertNotNull("FieldFilter should not be null", fieldFilter);
        assertThat("Default FieldFilter should be StaticFieldFilter",
                fieldFilter, Matchers.instanceOf(StaticFieldFilter.class));

        // ---- MethodFilter ----------------------------------------------------
        Method getMethodFilter = optClass.getMethod("getMethodFilter");
        Object methodFilter = getMethodFilter.invoke(defaultOptions);
        assertNotNull("MethodFilter should not be null", methodFilter);
        assertThat("Default MethodFilter should be DefaultMethodFilter",
                methodFilter, Matchers.instanceOf(DefaultMethodFilter.class));

        // ---- Boolean flags (a representative sample) --------------------
        // The exact flag names are not part of the public API, so we use reflection
        // to check a few common defaults that are expected to be true.
        Method isWriteRoot = optClass.getMethod("isWriteRoot");
        Boolean writeRoot = (Boolean) isWriteRoot.invoke(defaultOptions);
        assertTrue("writeRoot flag should be true by default", writeRoot);

        Method isWriteClass = optClass.getMethod("isWriteClass");
        Boolean writeClass = (Boolean) isWriteClass.invoke(defaultOptions);
        assertTrue("writeClass flag should be true by default", writeClass);
    }
}
