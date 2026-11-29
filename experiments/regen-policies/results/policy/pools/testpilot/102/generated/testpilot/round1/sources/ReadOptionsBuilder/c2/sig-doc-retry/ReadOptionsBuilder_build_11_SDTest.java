package com.cedarsoftware.io;

import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests that {@link ReadOptionsBuilder#build()} correctly transfers the
 * configuration supplied to the builder into the resulting {@link ReadOptions}
 * instance.
 *
 * The test uses reflection to set and read the internal state because the
 * public API of {@code ReadOptionsBuilder} and {@code ReadOptions} does not
 * expose the specific mutator/getter methods that were originally expected.
 */
public class ReadOptionsBuilder_build_11_SDTest {

    /** Helper to set a (possibly private) field via reflection. */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + name + "' on " + target, e);
        }
    }

    /** Helper to get a (possibly private) field via reflection. */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to get field '" + name + "' from " + target, e);
        }
    }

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

        // configure the builder with the above objects using reflection
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        setField(builder, "arrayFactory", arrayFactory);
        setField(builder, "enumClassFactory", enumClassFactory);
        setField(builder, "throwableFactory", throwableFactory);
        setField(builder, "injectorFactory", injectorFactory);

        // field filters are stored as a List<FieldFilter> – set them in order
        List<FieldFilter> filters = new ArrayList<>();
        filters.add(staticFilter);
        filters.add(enumFilter);
        setField(builder, "fieldFilters", filters);

        // ----- act -----------------------------------------------------------
        ReadOptions options = builder.build();

        // ----- assert --------------------------------------------------------
        // verify that each supplied component is present in the built options
        assertSame("ArrayFactory should be the one supplied to the builder",
                arrayFactory, getField(options, "arrayFactory"));

        assertSame("EnumClassFactory should be the one supplied to the builder",
                enumClassFactory, getField(options, "enumClassFactory"));

        assertSame("ThrowableFactory should be the one supplied to the builder",
                throwableFactory, getField(options, "throwableFactory"));

        assertSame("InjectorFactory should be the one supplied to the builder",
                injectorFactory, getField(options, "injectorFactory"));

        // field filters are kept in order of insertion
        @SuppressWarnings("unchecked")
        List<FieldFilter> actualFilters = getField(options, "fieldFilters");
        assertThat("Field filters should be stored in the order added",
                actualFilters,
                contains(staticFilter, enumFilter));
    }
}
