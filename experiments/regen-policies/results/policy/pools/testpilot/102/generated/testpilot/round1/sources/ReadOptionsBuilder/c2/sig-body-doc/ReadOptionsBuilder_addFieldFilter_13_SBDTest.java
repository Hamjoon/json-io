package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a concrete FieldFilter implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = new StaticFieldFilter();

        // Act – add the filter to the builder
        ReadOptionsBuilder returned = builder.addFieldFilter(filter);

        // Assert – the builder should be returned for chaining
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'fieldFilters' list
        Field filtersListField = options.getClass().getDeclaredField("fieldFilters");
        filtersListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersListField.get(options);

        // Verify that the list now contains the filter we added
        assertNotNull("fieldFilters list should not be null", filters);
        assertTrue("fieldFilters should contain the added filter", filters.contains(filter));
    }
}
