package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SDTest {

    // Simple class used for the filter test
    public static class Dummy {
        public String getValue() { return "value"; }
        public String getOther() { return "other"; }
    }

    /**
     * Verify that {@code WriteOptionsBuilder#addNamedMethodFilter(String, Class<?>, String)}
     * adds a {@link NamedMethodFilter} to the internal filter list with the expected
     * configuration.
     */
    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a fresh builder
        // The current version of WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Capture the filter list before the call (using reflection because the field is private)
        List<MethodFilter> before = getMethodFilters(builder);
        int beforeSize = before.size();

        // Act – add a named method filter for Dummy.getValue()
        String filterName = "myFilter";
        builder.addNamedMethodFilter(filterName, Dummy.class, "getValue");

        // Assert – the filter list grew by one
        List<MethodFilter> after = getMethodFilters(builder);
        assertEquals("Filter list should contain one more element", beforeSize + 1, after.size());

        // The newly added filter should be the last element
        MethodFilter added = after.get(after.size() - 1);
        assertTrue("Added filter should be a NamedMethodFilter", added instanceof NamedMethodFilter);
        NamedMethodFilter named = (NamedMethodFilter) added;

        // Verify the internal state of the NamedMethodFilter via reflection
        // (the class does not expose getters for these fields)
        Field nameField = NamedMethodFilter.class.getDeclaredField("filterName");
        nameField.setAccessible(true);
        assertEquals("Filter name should match", filterName, nameField.get(named));

        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        assertEquals("Filter class should match", Dummy.class, classField.get(named));

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        assertEquals("Method name should match", "getValue", methodField.get(named));
    }

    /**
     * Helper that uses reflection to obtain the private {@code methodFilters} list from a
     * {@link WriteOptionsBuilder} instance.
     */
    @SuppressWarnings("unchecked")
    private List<MethodFilter> getMethodFilters(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        return (List<MethodFilter>) field.get(builder);
    }
}
