package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SBDTest {

    /** Simple class used to exercise the NamedMethodFilter. */
    static class SampleClass {
        public int getValue() { return 42; }
        public int other() { return 0; }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a NamedMethodFilter for SampleClass.getValue()
        String filterName = "myFilter";
        builder.addNamedMethodFilter(filterName, SampleClass.class, "getValue");

        // -----------------------------------------------------------------
        // The WriteOptionsBuilder stores the filters in a private field called
        // 'options', which itself contains a private Map<String,MethodFilter>
        // called 'methodFilters'.  Use reflection to reach into those fields.
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert that the map exists and contains the filter we added
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the added filter", methodFilters.containsKey(filterName));

        // Retrieve the filter and verify its concrete type
        MethodFilter filter = methodFilters.get(filterName);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // -----------------------------------------------------------------
        // Verify that the NamedMethodFilter holds the expected class and method name.
        // The implementation may expose these values via private fields or via
        // accessor methods.  We try the accessor methods first; if they are not
        // present we fall back to field access.
        // -----------------------------------------------------------------
        Class<?> targetClass = getValueViaMethodOrField(namedFilter, "getTargetClass", "targetClass");
        assertEquals("Target class should match the one supplied", SampleClass.class, targetClass);

        String methodName = getValueViaMethodOrField(namedFilter, "getMethodName", "methodName");
        assertEquals("Method name should match the one supplied", "getValue", methodName);
    }

    /**
     * Helper that first tries to invoke a no‑arg method with the supplied name.
     * If the method does not exist, it falls back to reading a field with the
     * supplied name.  The returned value is cast to the expected type.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getValueViaMethodOrField(Object instance, String methodName, String fieldName) throws Exception {
        // Try accessor method
        try {
            Method m = instance.getClass().getDeclaredMethod(methodName);
            m.setAccessible(true);
            return (T) m.invoke(instance);
        } catch (NoSuchMethodException ignored) {
            // fall back to field
        }

        // Try field
        Field f = instance.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(instance);
    }
}
