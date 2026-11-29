package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests that {@link ReadOptionsBuilder#build()} correctly transfers the
 * configuration supplied to the builder into the resulting {@link ReadOptions}
 * instance.
 */
public class ReadOptionsBuilder_build_11_STest {

    @Test
    public void testBuild() {
        // ----- Arrange -------------------------------------------------------
        // Create mock factories so we can verify identity later.
        ArrayFactory arrayFactory = Mockito.mock(ArrayFactory.class);
        EnumClassFactory enumFactory = Mockito.mock(EnumClassFactory.class);
        ThrowableFactory throwableFactory = Mockito.mock(ThrowableFactory.class);
        InjectorFactory injectorFactory = Mockito.mock(InjectorFactory.class);

        // Create concrete field filters (they have no state, so real instances are fine).
        EnumFieldFilter enumFilter = new EnumFieldFilter();
        StaticFieldFilter staticFilter = new StaticFieldFilter();

        // ----- Act -----------------------------------------------------------
        // Build a ReadOptions instance with all custom components.
        ReadOptions options = new ReadOptionsBuilder()
                .withArrayFactory(arrayFactory)
                .withEnumClassFactory(enumFactory)
                .withThrowableFactory(throwableFactory)
                .withInjectorFactory(injectorFactory)
                .withFieldFilter(enumFilter)
                .withFieldFilter(staticFilter)
                .build();

        // ----- Assert --------------------------------------------------------
        // Verify that each component is exactly the one we supplied.
        assertSame("ArrayFactory should be the one supplied", arrayFactory, options.getArrayFactory());
        assertSame("EnumClassFactory should be the one supplied", enumFactory, options.getEnumClassFactory());
        assertSame("ThrowableFactory should be the one supplied", throwableFactory, options.getThrowableFactory());
        assertSame("InjectorFactory should be the one supplied", injectorFactory, options.getInjectorFactory());

        // Verify that the field‑filter list contains both filters we added.
        List<FieldFilter> filters = options.getFieldFilters();
        assertNotNull("Field filters list should not be null", filters);
        assertThat("Field filters should contain both supplied filters",
                filters, containsInAnyOrder(enumFilter, staticFilter));
    }
}
