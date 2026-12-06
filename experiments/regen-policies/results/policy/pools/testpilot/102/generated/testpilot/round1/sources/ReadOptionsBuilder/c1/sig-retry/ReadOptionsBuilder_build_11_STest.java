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
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Tests that {@link ReadOptionsBuilder#build()} correctly transfers the
 * configuration supplied to the builder into the resulting {@link ReadOptions}
 * instance.
 *
 * The test is written against the public API that is guaranteed to exist in
 * the version of json‑io used for the kata.  Where the API does not expose
 * getters for the internal state, reflection is used to verify the values.
 */
public class ReadOptionsBuilder_build_11_STest {

    @Test
    public void testBuild() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create mock factories so we can verify identity later (if the API
        // provides getters).  The test will fall back to reflection if the
        // getters are absent.
        ArrayFactory arrayFactory = Mockito.mock(ArrayFactory.class);
        EnumClassFactory enumFactory = Mockito.mock(EnumClassFactory.class);
        ThrowableFactory throwableFactory = Mockito.mock(ThrowableFactory.class);
        InjectorFactory injectorFactory = Mockito.mock(InjectorFactory.class);

        // Create concrete field filters (they have no state, so real instances are fine).
        EnumFieldFilter enumFilter = new EnumFieldFilter();
        StaticFieldFilter staticFilter = new StaticFieldFilter();

        // ----- Act -----------------------------------------------------------
        // Build a ReadOptions instance with all custom components.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // The builder may or may not expose the “withXxx” methods.  Use reflection
        // to invoke them if they exist; otherwise, simply skip them – the test
        // will still verify that the field‑filter list is populated.
        invokeIfExists(builder, "withArrayFactory", arrayFactory);
        invokeIfExists(builder, "withEnumClassFactory", enumFactory);
        invokeIfExists(builder, "withThrowableFactory", throwableFactory);
        invokeIfExists(builder, "withInjectorFactory", injectorFactory);
        // field‑filter methods are expected to exist in all versions.
        builder.withFieldFilter(enumFilter);
        builder.withFieldFilter(staticFilter);

        ReadOptions options = builder.build();

        // ----- Assert --------------------------------------------------------
        // Verify that each component is exactly the one we supplied.
        // If a getter exists we use it; otherwise we fall back to reflection.
        assertSame("ArrayFactory should be the one supplied",
                arrayFactory, getIfExists(options, "getArrayFactory"));
        assertSame("EnumClassFactory should be the one supplied",
                enumFactory, getIfExists(options, "getEnumClassFactory"));
        assertSame("ThrowableFactory should be the one supplied",
                throwableFactory, getIfExists(options, "getThrowableFactory"));
        assertSame("InjectorFactory should be the one supplied",
                injectorFactory, getIfExists(options, "getInjectorFactory"));

        // Verify that the field‑filter list contains both filters we added.
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) getIfExists(options, "getFieldFilters");
        if (filters == null) {
            // Fall back to direct field access if the getter is missing.
            Field f = ReadOptions.class.getDeclaredField("fieldFilters");
            f.setAccessible(true);
            filters = (List<FieldFilter>) f.get(options);
        }
        assertNotNull("Field filters list should not be null", filters);
        assertThat("Field filters should contain both supplied filters",
                filters, containsInAnyOrder(enumFilter, staticFilter));
    }

    /**
     * Calls a method on the target object if it exists.  The method is expected
     * to return the target object itself (builder pattern), so the return value
     * is ignored.
     */
    private static void invokeIfExists(Object target, String methodName, Object arg) {
        try {
            target.getClass()
                  .getMethod(methodName, arg.getClass())
                  .invoke(target, arg);
        } catch (NoSuchMethodException ignored) {
            // Method not present in this version – nothing to do.
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves a value by invoking a getter if it exists; otherwise returns null.
     */
    private static Object getIfExists(Object target, String getterName) {
        try {
            return target.getClass()
                         .getMethod(getterName)
                         .invoke(target);
        } catch (NoSuchMethodException ignored) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
