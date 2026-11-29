package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_build_11_SUTest {

    /** Helper to read a (possibly private) field via reflection. */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read field '" + name + "' from " + target, e);
        }
    }

    @Test
    public void testBuild() {
        // ----- arrange -------------------------------------------------------
        // create mock collaborators for the builder
        ArrayFactory mockArrayFactory = mock(ArrayFactory.class);
        EnumClassFactory mockEnumFactory = mock(EnumClassFactory.class);
        ThrowableFactory mockThrowableFactory = mock(ThrowableFactory.class);
        InjectorFactory mockInjectorFactory = mock(InjectorFactory.class);
        FieldFilter mockFieldFilter = mock(FieldFilter.class);

        // configure the builder with a mixture of defaults and custom values
        // NOTE: the actual builder in the library uses the "withXxx" naming convention
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects()                     // enable JSON‑object return mode
                .withArrayFactory(mockArrayFactory)       // custom array factory
                .withEnumClassFactory(mockEnumFactory)    // custom enum factory
                .withThrowableFactory(mockThrowableFactory) // custom throwable factory
                .withInjectorFactory(mockInjectorFactory)  // custom injector factory
                .withFieldFilter(mockFieldFilter);         // custom field filter

        // ----- act -----------------------------------------------------------
        ReadOptions options = builder.build();

        // ----- assert --------------------------------------------------------
        // the built object must not be null
        assertNotNull("ReadOptions should be created", options);

        // verify that the builder correctly propagated the flag (via reflection)
        Boolean returnAsJsonObjects = (Boolean) getField(options, "returnAsJsonObjects");
        assertNotNull("returnAsJsonObjects field should exist", returnAsJsonObjects);
        assertTrue("returnAsJsonObjects flag should be true", returnAsJsonObjects);

        // verify that each custom component is stored unchanged (via reflection)
        assertSame("ArrayFactory should be the one supplied to the builder",
                mockArrayFactory, getField(options, "arrayFactory"));

        assertSame("EnumClassFactory should be the one supplied to the builder",
                mockEnumFactory, getField(options, "enumClassFactory"));

        assertSame("ThrowableFactory should be the one supplied to the builder",
                mockThrowableFactory, getField(options, "throwableFactory"));

        assertSame("InjectorFactory should be the one supplied to the builder",
                mockInjectorFactory, getField(options, "injectorFactory"));

        // field filters are stored as an array (or possibly a List); ensure our filter appears
        Object filtersObj = getField(options, "fieldFilters");
        assertNotNull("Field filters container must not be null", filtersObj);

        FieldFilter[] filtersArray;
        if (filtersObj instanceof FieldFilter[]) {
            filtersArray = (FieldFilter[]) filtersObj;
        } else if (filtersObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<FieldFilter> list = (List<FieldFilter>) filtersObj;
            filtersArray = list.toArray(new FieldFilter[0]);
        } else {
            fail("Unexpected type for fieldFilters: " + filtersObj.getClass());
            return; // unreachable
        }

        assertEquals("Exactly one field filter should be present", 1, filtersArray.length);
        assertSame("The field filter should be the one supplied to the builder",
                mockFieldFilter, filtersArray[0]);

        // ----- additional sanity check ---------------------------------------
        // building a default options object should have sensible defaults
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertNotNull("Default ReadOptions should be created", defaultOptions);

        Boolean defaultReturnFlag = (Boolean) getField(defaultOptions, "returnAsJsonObjects");
        assertNotNull("Default returnAsJsonObjects field should exist", defaultReturnFlag);
        assertFalse("Default returnAsJsonObjects should be false", defaultReturnFlag);

        // default factories should not be null (library provides defaults)
        assertNotNull("Default ArrayFactory should be non‑null", getField(defaultOptions, "arrayFactory"));
        assertNotNull("Default EnumClassFactory should be non‑null", getField(defaultOptions, "enumClassFactory"));
        assertNotNull("Default ThrowableFactory should be non‑null", getField(defaultOptions, "throwableFactory"));
        assertNotNull("Default InjectorFactory should be non‑null", getField(defaultOptions, "injectorFactory"));

        // default field filters may be empty but must not be null
        Object defaultFilters = getField(defaultOptions, "fieldFilters");
        assertNotNull("Default field filters container must not be null", defaultFilters);
        // If it's an array, ensure length is zero; if it's a List, ensure it's empty.
        if (defaultFilters instanceof FieldFilter[]) {
            assertEquals("Default field filters array should be empty", 0, ((FieldFilter[]) defaultFilters).length);
        } else if (defaultFilters instanceof List) {
            @SuppressWarnings("unchecked")
            List<FieldFilter> list = (List<FieldFilter>) defaultFilters;
            assertTrue("Default field filters list should be empty", list.isEmpty());
        } else {
            fail("Unexpected type for default fieldFilters: " + defaultFilters.getClass());
        }
    }
}
