package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SBUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean shouldExclude(java.lang.reflect.Method method) {
                // never exclude – the logic is irrelevant for this test
                return false;
            }
        };

        // Act – add the filter under a known name
        builder.addMethodFilter("myTestFilter", filter);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // The 'options' object holds a Map<String,MethodFilter> called 'methodFilters'
        Field methodFiltersField = optionsObj.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(optionsObj);

        // Assert – the map contains the filter we added and the stored instance is the same
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key we added", methodFilters.containsKey("myTestFilter"));
        assertSame("Stored filter should be the same instance that was added", filter, methodFilters.get("myTestFilter"));
    }
}
