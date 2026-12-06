package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_STest {

    @Test
    public void testRemoveFieldFilter() {
        // Arrange – create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter filter = new StaticFieldFilter(); // any concrete FieldFilter works
        builder.addFieldFilter("myFilter", filter);

        // Use the accessor infrastructure to reach the private fieldFilters map
        AccessorFactory accessorFactory = new AccessorFactory(
                new GetMethodAccessorFactory(),
                new IsMethodAccessorFactory()
        );
        Accessor accessor = accessorFactory.createAccessor(WriteOptionsBuilder.class, "fieldFilters");

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) accessor.get(builder);

        // Verify the filter is present after addition
        assertTrue("Filter should be present after addFieldFilter()", fieldFilters.containsKey("myFilter"));

        // Act – remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert – the filter is no longer in the internal map
        assertFalse("Filter should be removed after removeFieldFilter()", fieldFilters.containsKey("myFilter"));
    }
}
