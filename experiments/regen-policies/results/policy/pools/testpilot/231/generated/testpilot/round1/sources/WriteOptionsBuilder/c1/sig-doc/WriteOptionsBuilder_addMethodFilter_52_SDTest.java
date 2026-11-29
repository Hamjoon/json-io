package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SDTest {

    @Test
    public void testAddMethodFilter() {
        // Arrange – create a builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean filter(Accessor accessor) {
                // filter everything – the actual logic is irrelevant for this test
                return true;
            }
        };

        // Act – add the filter to the builder
        builder.addMethodFilter("myFilter", filter);

        // Assert – the filter must be stored inside the builder under the given name
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
            field.setAccessible(true);
            Object mapObj = field.get(builder);
            assertTrue("methodFilters field should be a Map", mapObj instanceof Map);

            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapObj;

            assertTrue("Filter map should contain the added key", methodFilters.containsKey("myFilter"));
            assertSame("Stored filter should be the same instance that was added", filter, methodFilters.get("myFilter"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access methodFilters field via reflection: " + e);
        }
    }
}
