package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_STest {

    @Test
    public void testGetDefaultWriteOptions() throws Exception {
        // Obtain the default WriteOptions instance
        WriteOptions options = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull("Default WriteOptions should not be null", options);

        // -----------------------------------------------------------------
        // Verify that the default accessor factories contain the expected
        // factories (GetMethodAccessorFactory and IsMethodAccessorFactory)
        // -----------------------------------------------------------------
        Field accessorFactoriesField = WriteOptions.class.getDeclaredField("accessorFactories");
        accessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> accessorFactories = (List<Object>) accessorFactoriesField.get(options);
        assertNotNull("accessorFactories list should not be null", accessorFactories);
        assertThat("accessorFactories should contain GetMethodAccessorFactory",
                accessorFactories, hasItem(instanceOf(GetMethodAccessorFactory.class)));
        assertThat("accessorFactories should contain IsMethodAccessorFactory",
                accessorFactories, hasItem(instanceOf(IsMethodAccessorFactory.class)));

        // -----------------------------------------------------------------
        // Verify that the default field filter is an EnumFieldFilter
        // -----------------------------------------------------------------
        Field fieldFilterField = WriteOptions.class.getDeclaredField("fieldFilter");
        fieldFilterField.setAccessible(true);
        Object fieldFilter = fieldFilterField.get(options);
        assertNotNull("fieldFilter should not be null", fieldFilter);
        assertThat("fieldFilter should be an instance of EnumFieldFilter",
                fieldFilter, instanceOf(EnumFieldFilter.class));

        // -----------------------------------------------------------------
        // Verify that the default method filter is a DefaultMethodFilter
        // -----------------------------------------------------------------
        Field methodFilterField = WriteOptions.class.getDeclaredField("methodFilter");
        methodFilterField.setAccessible(true);
        Object methodFilter = methodFilterField.get(options);
        assertNotNull("methodFilter should not be null", methodFilter);
        assertThat("methodFilter should be an instance of DefaultMethodFilter",
                methodFilter, instanceOf(DefaultMethodFilter.class));
    }
}
