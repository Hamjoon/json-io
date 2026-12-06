package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests that {@link ReadOptionsBuilder#build()} correctly transfers the
 * configuration supplied to the builder into the resulting {@link ReadOptions}
 * instance.
 */
public class ReadOptionsBuilder_build_11_SDTest {

    @Test
    public void testBuild() {
        // ----- arrange -------------------------------------------------------
        // create mocks / concrete objects for the builder
        ArrayFactory arrayFactory = Mockito.mock(ArrayFactory.class);
        EnumClassFactory enumClassFactory = Mockito.mock(EnumClassFactory.class);
        ThrowableFactory throwableFactory = Mockito.mock(ThrowableFactory.class);
        InjectorFactory injectorFactory = Mockito.mock(InjectorFactory.class);

        FieldFilter staticFilter = new StaticFieldFilter();
        FieldFilter enumFilter = new EnumFieldFilter();

        // configure the builder with the above objects
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .withArrayFactory(arrayFactory)
                .withEnumClassFactory(enumClassFactory)
                .withThrowableFactory(throwableFactory)
                .withInjectorFactory(injectorFactory)
                .withFieldFilter(staticFilter)
                .withFieldFilter(enumFilter);

        // ----- act -----------------------------------------------------------
        ReadOptions options = builder.build();

        // ----- assert --------------------------------------------------------
        // verify that each supplied component is present in the built options
        assertSame("ArrayFactory should be the one supplied to the builder",
                arrayFactory, options.getArrayFactory());

        assertSame("EnumClassFactory should be the one supplied to the builder",
                enumClassFactory, options.getEnumClassFactory());

        assertSame("ThrowableFactory should be the one supplied to the builder",
                throwableFactory, options.getThrowableFactory());

        assertSame("InjectorFactory should be the one supplied to the builder",
                injectorFactory, options.getInjectorFactory());

        // field filters are kept in order of insertion
        assertThat("Field filters should be stored in the order added",
                options.getFieldFilters(),
                contains(staticFilter, enumFilter));
    }
}
