package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_11_STest {

    // simple class with a method that we will filter out
    public static class Dummy {
        public void hiddenMethod() { /* no‑op */ }
        public void visibleMethod() { /* no‑op */ }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – obtain the private static map that holds permanent filters
        // --------------------------------------------------------------------
        java.lang.reflect.Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentMap = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state for this test
        permanentMap.remove("myFilter");

        // --------------------------------------------------------------------
        // Act – add a permanent named method filter for Dummy.hiddenMethod
        // --------------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter("myFilter", Dummy.class, "hiddenMethod");

        // --------------------------------------------------------------------
        // Assert – the map now contains the filter under the given name
        // --------------------------------------------------------------------
        assertTrue("Permanent filter map should contain the new entry", permanentMap.containsKey("myFilter"));
        MethodFilter filter = permanentMap.get("myFilter");
        assertNotNull("Filter should not be null", filter);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // Cast to the concrete type so we can call the accept(Method) method that
        // is defined on NamedMethodFilter.
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // --------------------------------------------------------------------
        // Verify filter behaviour – it should reject the targeted method and
        // accept other methods.
        // --------------------------------------------------------------------
        Method hidden = Dummy.class.getDeclaredMethod("hiddenMethod");
        Method visible = Dummy.class.getDeclaredMethod("visibleMethod");
        Method toString = Object.class.getMethod("toString");

        // The filter should block the hidden method
        assertFalse("NamedMethodFilter should reject the specified method",
                namedFilter.accept(hidden));

        // The filter should allow other methods on the same class
        assertTrue("NamedMethodFilter should accept other methods on the same class",
                namedFilter.accept(visible));

        // The filter should also accept methods from other classes
        assertTrue("NamedMethodFilter should accept methods from other classes",
                namedFilter.accept(toString));

        // --------------------------------------------------------------------
        // Clean up – remove the test entry so it does not affect other tests
        // --------------------------------------------------------------------
        permanentMap.remove("myFilter");
        assertFalse("Permanent filter map should be clean after removal", permanentMap.containsKey("myFilter"));
    }
}
