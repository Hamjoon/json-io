package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_STest {

    // simple classes used for the test
    public static class Sample {
        public void targetMethod() {}
        public void otherMethod() {}
    }

    public static class Other {
        public void targetMethod() {}
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act
        builder.addNamedMethodFilter("myFilter", Sample.class, "targetMethod");

        // use reflection to obtain the private map that holds the method filters
        java.lang.reflect.Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(builder);

        // assert that the filter was added under the correct name
        assertTrue("Filter map should contain key 'myFilter'", methodFilters.containsKey("myFilter"));

        MethodFilter filter = methodFilters.get("myFilter");
        assertNotNull("Filter instance should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Cast to the concrete type that actually defines the accept(Method) method
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // obtain Method objects for testing the filter behaviour
        Method targetMethod = Sample.class.getMethod("targetMethod");
        Method otherMethod = Sample.class.getMethod("otherMethod");
        Method otherClassMethod = Other.class.getMethod("targetMethod");

        // the filter should reject the specified method on the specified class
        assertFalse("NamedMethodFilter should reject the targeted method on Sample",
                namedFilter.accept(targetMethod));

        // it should accept other methods on the same class
        assertTrue("NamedMethodFilter should accept non‑targeted method on Sample",
                namedFilter.accept(otherMethod));

        // it should accept a method with the same name on a different class
        assertTrue("NamedMethodFilter should accept same‑named method on a different class",
                namedFilter.accept(otherClassMethod));
    }
}
