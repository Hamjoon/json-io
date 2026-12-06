package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SBDTest {

    // Simple bean used for the test
    public static class TestBean {
        public String getValue() { return "value"; }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a WriteOptionsBuilder and add a NamedMethodFilter
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myFilter";
        builder.addNamedMethodFilter(filterName, TestBean.class, "getValue");

        // ------------------------------------------------------------
        // 2. Reach into the private WriteOptions instance to obtain the
        //    methodFilters map and verify the filter was stored correctly.
        // ------------------------------------------------------------
        // WriteOptionsBuilder has a private field called "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class (inner static) holds a Map<String,MethodFilter>
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the added filter", methodFilters.containsKey(filterName));

        MethodFilter filter = methodFilters.get(filterName);
        assertTrue("Stored filter should be a NamedMethodFilter", filter instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // ------------------------------------------------------------
        // 3. Verify the internal state of the NamedMethodFilter (class & name)
        // ------------------------------------------------------------
        // NamedMethodFilter stores the target class and method name in private fields.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class should match the one supplied", TestBean.class, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name should match the one supplied", "getValue", storedMethodName);

        // ------------------------------------------------------------
        // 4. Verify the filter's behaviour: it should reject an accessor
        //    that matches the class and method name.
        // ------------------------------------------------------------
        Method getter = TestBean.class.getMethod("getValue");
        AccessorFactory accessorFactory = new GetMethodAccessorFactory();
        Accessor accessor = accessorFactory.createAccessor(getter);

        // The filter returns true when the accessor should be excluded.
        assertTrue("NamedMethodFilter should filter out the matching accessor",
                namedFilter.filter(accessor));
    }
}
