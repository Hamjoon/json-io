package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SBDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a simple MethodFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filterA = new MethodFilter() {
            @Override
            public boolean filter(Accessor accessor) {
                // simple stub – never filter anything
                return false;
            }
        };
        MethodFilter filterB = new MethodFilter() {
            @Override
            public boolean filter(Accessor accessor) {
                // another stub – always filter everything
                return true;
            }
        };

        // Act – add the first filter
        builder.addMethodFilter("myFilter", filterA);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'methodFilters' map
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert – the map contains the filter under the given name
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance that was added", filterA, methodFilters.get("myFilter"));
        assertEquals("There should be exactly one filter stored", 1, methodFilters.size());

        // Act – add another filter with the same name (should replace the previous one)
        builder.addMethodFilter("myFilter", filterB);

        // Re‑fetch the map (the same map instance is reused, but we read it again for clarity)
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFiltersAfterReplace = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert – the map still has size 1 and now holds filterB
        assertEquals("Replacing a filter with the same name should not change map size", 1, methodFiltersAfterReplace.size());
        assertSame("The filter should have been replaced with the new instance", filterB, methodFiltersAfterReplace.get("myFilter"));
    }
}
