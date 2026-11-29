package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_STest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange – create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The FieldFilter interface is not public in the test classpath, so obtain it via reflection
        Class<?> fieldFilterClass = Class.forName("com.cedarsoftware.io.reflect.filters.field.FieldFilter");

        // Create a dummy implementation of FieldFilter using a dynamic proxy
        Object dummyFilter = Proxy.newProxyInstance(
                fieldFilterClass.getClassLoader(),
                new Class[]{fieldFilterClass},
                (proxy, method, args) -> null
        );

        // Add the dummy filter to the builder
        builder.addFieldFilter("myFilter", dummyFilter);

        // Use reflection to reach the private fieldFilters map inside WriteOptionsBuilder
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> fieldFilters = (Map<String, Object>) fieldFiltersField.get(builder);

        // Verify the filter is present after addition
        assertTrue("Filter should be present after addFieldFilter()", fieldFilters.containsKey("myFilter"));

        // Act – remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert – the filter is no longer in the internal map
        assertFalse("Filter should be removed after removeFieldFilter()", fieldFilters.containsKey("myFilter"));
    }
}
