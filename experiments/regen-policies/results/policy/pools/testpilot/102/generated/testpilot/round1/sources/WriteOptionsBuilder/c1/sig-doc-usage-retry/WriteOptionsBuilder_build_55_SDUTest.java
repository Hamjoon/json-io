package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SDUTest {

    @Test
    public void testBuild() {
        // Arrange – configure the builder with a mixture of options and filters
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                // the API expects a class‑name pattern and the filter instance
                .addFieldFilter("*", new StaticFieldFilter())
                .addMethodFilter("*", new DefaultMethodFilter());

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – verify that the options reflect the builder configuration
        assertTrue("prettyPrint should be true", options.isPrettyPrint());
        assertTrue("writeLongsAsStrings should be true", options.isWriteLongsAsStrings());

        // The field filters map must contain the entry we added
        Map<String, List<?>> fieldFilters = options.getFieldFilters();
        assertNotNull("fieldFilters map must not be null", fieldFilters);
        assertTrue("fieldFilters should contain the wildcard key '*'", fieldFilters.containsKey("*"));
        List<?> fieldList = fieldFilters.get("*");
        assertNotNull("field filter list for '*' must not be null", fieldList);
        assertEquals("Exactly one field filter should be present for '*'", 1, fieldList.size());
        assertTrue("Field filter should be instance of StaticFieldFilter",
                fieldList.get(0) instanceof StaticFieldFilter);

        // The method filters map must contain the entry we added
        Map<String, List<?>> methodFilters = options.getMethodFilters();
        assertNotNull("methodFilters map must not be null", methodFilters);
        assertTrue("methodFilters should contain the wildcard key '*'", methodFilters.containsKey("*"));
        List<?> methodList = methodFilters.get("*");
        assertNotNull("method filter list for '*' must not be null", methodList);
        assertEquals("Exactly one method filter should be present for '*'", 1, methodList.size());
        assertTrue("Method filter should be instance of DefaultMethodFilter",
                methodList.get(0) instanceof DefaultMethodFilter);
    }
}
