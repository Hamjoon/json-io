package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#build()}.
 */
public class WriteOptionsBuilder_build_55_STest {

    @Test
    public void testBuild() {
        // ----- custom configuration -------------------------------------------------
        AccessorFactory customFactory = Mockito.mock(AccessorFactory.class);
        FieldFilter customFieldFilter = new StaticFieldFilter();
        MethodFilter customMethodFilter = new NamedMethodFilter("toString");
        String customIndent = "  ";
        int customVersion = 42;

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .withAccessorFactory(customFactory)
                .withFieldFilter(customFieldFilter)
                .withMethodFilter(customMethodFilter)
                .withIndent(customIndent)
                .withVersion(customVersion);

        WriteOptions options = builder.build();

        // ----- verify that the custom values are present in the built object ----------
        assertSame("AccessorFactory should be the one supplied to the builder",
                customFactory, options.getAccessorFactory());
        assertSame("FieldFilter should be the one supplied to the builder",
                customFieldFilter, options.getFieldFilter());
        assertSame("MethodFilter should be the one supplied to the builder",
                customMethodFilter, options.getMethodFilter());
        assertEquals("Indent should be the one supplied to the builder",
                customIndent, options.getIndent());
        assertEquals("Version should be the one supplied to the builder",
                customVersion, options.getVersion());

        // ----- default configuration -------------------------------------------------
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();

        // default accessor factory is a GetMethodAccessorFactory instance
        assertNotNull("Default AccessorFactory must not be null", defaultOptions.getAccessorFactory());
        assertThat("Default AccessorFactory should be a GetMethodAccessorFactory",
                defaultOptions.getAccessorFactory(), Matchers.instanceOf(GetMethodAccessorFactory.class));

        // other defaults (indent and version) are expected to be null / 0
        assertNull("Default indent should be null", defaultOptions.getIndent());
        assertEquals("Default version should be 0", 0, defaultOptions.getVersion());
    }
}
