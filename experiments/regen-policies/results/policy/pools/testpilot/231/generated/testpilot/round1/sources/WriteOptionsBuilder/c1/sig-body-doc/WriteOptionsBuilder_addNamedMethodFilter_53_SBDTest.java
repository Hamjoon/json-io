package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_SBDTest {

    // a simple class used for the filter target
    private static class Dummy {
        public String getValue() { return "value"; }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myFilter";
        Class<?> targetClass = Dummy.class;
        String methodName = "getValue";

        // act
        builder.addNamedMethodFilter(filterName, targetClass, methodName);

        // reflectively obtain the internal options object
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // reflectively obtain the methodFilters map from the options object
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // assert that the filter was added with the correct name
        assertTrue("methodFilters should contain the added filter name", methodFilters.containsKey(filterName));

        // assert that the filter instance is a NamedMethodFilter
        MethodFilter filter = methodFilters.get(filterName);
        assertNotNull("filter instance should not be null", filter);
        assertTrue("filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // verify the internal state of the NamedMethodFilter
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // use reflection to read the private fields of NamedMethodFilter
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should match the target class", targetClass, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the supplied method name", methodName, storedMethodName);
    }
}
