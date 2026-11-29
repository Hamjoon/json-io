package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SBDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange – create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myTestFilter";
        FieldFilter filter = new StaticFieldFilter();
        builder.addFieldFilter(filterName, filter);

        // Use reflection to obtain the internal map that stores the filters
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(options);

        // Verify that the filter was added
        assertTrue("Filter map should contain the added filter before removal",
                filterMap.containsKey(filterName));

        // Act – remove the filter
        WriteOptionsBuilder returnedBuilder = builder.removeFieldFilter(filterName);

        // Assert – the same builder is returned (fluent API)
        assertSame("removeFieldFilter should return the same builder instance", builder, returnedBuilder);

        // Verify that the filter is no longer present
        assertFalse("Filter map should not contain the filter after removal",
                filterMap.containsKey(filterName));
    }
}
