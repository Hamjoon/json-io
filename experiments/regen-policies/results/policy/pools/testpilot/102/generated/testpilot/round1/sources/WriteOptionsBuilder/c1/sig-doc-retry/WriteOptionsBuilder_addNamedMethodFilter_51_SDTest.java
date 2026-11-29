package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SDTest {

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a NamedMethodFilter
        String filterName = "myTestFilter";
        Class<?> targetClass = String.class;
        String targetMethod = "toString";
        builder.addNamedMethodFilter(filterName, targetClass, targetMethod);

        // Build the WriteOptions instance – this is where the filters are stored
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal methodFilters list from WriteOptions
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> methodFilters = (List<MethodFilter>) methodFiltersField.get(options);

        // Assert: the list contains exactly one filter
        assertEquals("Method filter list should contain exactly one element", 1, methodFilters.size());

        // The newly added filter should be a NamedMethodFilter
        MethodFilter addedFilter = methodFilters.get(0);
        assertTrue("Added filter should be a NamedMethodFilter", addedFilter instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) addedFilter;

        // Verify the internal state of the NamedMethodFilter via reflection
        Field nameField = NamedMethodFilter.class.getDeclaredField("filterName");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(namedFilter);
        assertEquals("Filter name should match", filterName, actualName);

        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        Class<?> actualClass = (Class<?>) classField.get(namedFilter);
        assertEquals("Filter class should match", targetClass, actualClass);

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        String actualMethod = (String) methodField.get(namedFilter);
        assertEquals("Filter method name should match", targetMethod, actualMethod);
    }
}
