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
        // NamedMethodFilter now requires the target class and the method name
        MethodFilter customMethodFilter = new NamedMethodFilter(Object.class, "toString");
        String customIndent = "  ";
        int customVersion = 42;

        // The builder in the current library uses fluent methods without the "with" prefix
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .accessorFactory(customFactory)
                .fieldFilter(customFieldFilter)
                .methodFilter(customMethodFilter)
                .indent(customIndent)
                .version(customVersion);

        WriteOptions options = builder.build();

        // ----- verify that the custom values are present in the built object ----------
        assertSame("AccessorFactory should be the one supplied to the builder",
                customFactory, options.accessorFactory());
        assertSame("FieldFilter should be the one supplied to the builder",
                customFieldFilter, options.fieldFilter());
        assertSame("MethodFilter should be the one supplied to the builder",
                customMethodFilter, options.methodFilter());
        assertEquals("Indent should be the one supplied to the builder",
                customIndent, options.indent());
        assertEquals("Version should be the one supplied to the builder",
                customVersion, options.version());

        // ----- default configuration -------------------------------------------------
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();

        // default accessor factory is a GetMethodAccessorFactory instance
        assertNotNull("Default AccessorFactory must not be null", defaultOptions.accessorFactory());
        assertThat("Default AccessorFactory should be a GetMethodAccessorFactory",
                defaultOptions.accessorFactory(), Matchers.instanceOf(GetMethodAccessorFactory.class));

        // other defaults (indent and version) are expected to be null / 0
        assertNull("Default indent should be null", defaultOptions.indent());
        assertEquals("Default version should be 0", 0, defaultOptions.version());
    }
}
