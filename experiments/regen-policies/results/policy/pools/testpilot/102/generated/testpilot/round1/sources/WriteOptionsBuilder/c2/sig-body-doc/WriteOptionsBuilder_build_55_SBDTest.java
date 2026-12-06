package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDTest {

    @Test
    public void testBuild() {
        // ------------------------------------------------------------
        // Arrange – configure a builder with a variety of options
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a field filter
        builder.fieldFilter(String.class, new EnumFieldFilter());

        // add a method filter
        builder.methodFilter(String.class, new DefaultMethodFilter());

        // add an accessor factory
        builder.accessorFactory(String.class, new GetMethodAccessorFactory());

        // include and exclude some field names
        builder.includedFieldNames(String.class, new HashSet<>(Collections.singletonList("included")));
        builder.excludedFieldNames(String.class, new HashSet<>(Collections.singletonList("excluded")));

        // ------------------------------------------------------------
        // Act – build the immutable WriteOptions instance
        // ------------------------------------------------------------
        WriteOptions options = builder.build();

        // ------------------------------------------------------------
        // Assert – the internal collections must be unmodifiable
        // ------------------------------------------------------------
        assertTrue("fieldFilters should be unmodifiable", isUnmodifiable(options.fieldFilters));
        assertTrue("methodFilters should be unmodifiable", isUnmodifiable(options.methodFilters));
        assertTrue("accessorFactories should be unmodifiable", isUnmodifiable(options.accessorFactories));
        assertTrue("includedFieldNames should be unmodifiable", isUnmodifiable(options.includedFieldNames));
        assertTrue("excludedFieldNames should be unmodifiable", isUnmodifiable(options.excludedFieldNames));

        // Verify that the values we supplied are present
        assertEquals("EnumFieldFilter should be stored for String.class",
                EnumFieldFilter.class,
                options.fieldFilters.get(String.class).getClass());

        assertEquals("DefaultMethodFilter should be stored for String.class",
                DefaultMethodFilter.class,
                options.methodFilters.get(String.class).getClass());

        assertEquals("GetMethodAccessorFactory should be stored for String.class",
                GetMethodAccessorFactory.class,
                options.accessorFactories.get(String.class).getClass());

        // ------------------------------------------------------------
        // Negative tests – attempts to modify must throw UnsupportedOperationException
        // ------------------------------------------------------------
        try {
            options.fieldFilters.put(Integer.class, new EnumFieldFilter());
            fail("Expected UnsupportedOperationException when modifying fieldFilters");
        } catch (UnsupportedOperationException ignored) { }

        try {
            ((Set<String>) ((Map<?, ?>) options.includedFieldNames).get(String.class)).add("newField");
            fail("Expected UnsupportedOperationException when modifying includedFieldNames set");
        } catch (UnsupportedOperationException ignored) { }
    }

    /**
     * Helper that returns true if the supplied object behaves like an unmodifiable {@link Map}
     * (i.e., a put operation throws {@link UnsupportedOperationException}).
     */
    private boolean isUnmodifiable(Object mapObj) {
        if (!(mapObj instanceof Map)) {
            return false;
        }
        Map<?, ?> map = (Map<?, ?>) mapObj;
        try {
            map.put(new Object(), new Object());
            return false;               // put succeeded – not unmodifiable
        } catch (UnsupportedOperationException e) {
            return true;                // expected behaviour
        } catch (Exception e) {
            return false;               // any other exception means we cannot treat it as unmodifiable
        }
    }
}
