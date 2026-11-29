package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_12_STest {

    // a simple class with a method that we will filter out
    public static class Sample {
        public String getSecret() { return "secret"; }
        public String getPublic() { return "public"; }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that holds permanent method filters
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean start for this test
        permanentFilters.remove("myFilter");

        assertFalse("Filter should not be present before adding", permanentFilters.containsKey("myFilter"));

        // -----------------------------------------------------------------
        // 2. Add a permanent named method filter for Sample.getSecret()
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter("myFilter", Sample.class, "getSecret");

        // -----------------------------------------------------------------
        // 3. Verify that the filter is stored in the map
        // -----------------------------------------------------------------
        assertTrue("Filter should be present after adding", permanentFilters.containsKey("myFilter"));
        MethodFilter filter = permanentFilters.get("myFilter");
        assertNotNull("Stored filter must not be null", filter);
        assertTrue("Stored filter must be a NamedMethodFilter", filter instanceof NamedMethodFilter);

        // -----------------------------------------------------------------
        // 4. Verify the internal state of the NamedMethodFilter
        // -----------------------------------------------------------------
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // Use reflection to read the private fields of NamedMethodFilter
        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        Class<?> filteredClass = (Class<?>) classField.get(namedFilter);
        assertEquals("Filtered class must match the supplied class", Sample.class, filteredClass);

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        String filteredMethodName = (String) methodField.get(namedFilter);
        assertEquals("Filtered method name must match the supplied name", "getSecret", filteredMethodName);

        // -----------------------------------------------------------------
        // 5. Verify that the filter actually rejects the targeted method
        // -----------------------------------------------------------------
        AccessorFactory accessorFactory = new AccessorFactory();
        accessorFactory.addFactory(new GetMethodAccessorFactory());
        accessorFactory.addFactory(new IsMethodAccessorFactory());

        // accessor for the method we want to filter out
        Accessor secretAccessor = accessorFactory.createAccessor(Sample.class, "getSecret");
        assertFalse("Filter should reject the getSecret method", namedFilter.accept(secretAccessor));

        // accessor for a method that should NOT be filtered
        Accessor publicAccessor = accessorFactory.createAccessor(Sample.class, "getPublic");
        assertTrue("Filter should allow other methods", namedFilter.accept(publicAccessor));

        // -----------------------------------------------------------------
        // 6. Clean up – remove the test filter so it does not affect other tests
        // -----------------------------------------------------------------
        permanentFilters.remove("myFilter");
        assertFalse("Filter should be removed after cleanup", permanentFilters.containsKey("myFilter"));
    }
}
