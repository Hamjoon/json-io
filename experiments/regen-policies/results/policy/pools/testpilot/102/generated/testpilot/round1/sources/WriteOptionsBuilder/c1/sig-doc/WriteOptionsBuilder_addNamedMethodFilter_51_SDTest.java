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

        // Use reflection to obtain the internal methodFilters list before adding anything
        Field methodFiltersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> beforeList = (List<MethodFilter>) methodFiltersField.get(builder);
        int beforeSize = beforeList.size();

        // Act: add a NamedMethodFilter
        String filterName = "myTestFilter";
        Class<?> targetClass = String.class;
        String targetMethod = "toString";
        builder.addNamedMethodFilter(filterName, targetClass, targetMethod);

        // Retrieve the methodFilters list again (the same list instance is used)
        @SuppressWarnings("unchecked")
        List<MethodFilter> afterList = (List<MethodFilter>) methodFiltersField.get(builder);
        int afterSize = afterList.size();

        // Assert: the list grew by exactly one element
        assertEquals("Method filter list should grow by one", beforeSize + 1, afterSize);

        // The newly added filter should be the last element in the list
        MethodFilter addedFilter = afterList.get(afterSize - 1);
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
