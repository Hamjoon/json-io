package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SDTest {

    @Test
    public void testBuild() throws Exception {
        // ----- default build -------------------------------------------------
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertNotNull("Default ReadOptions must not be null", defaultOptions);

        // Verify that default factories are non‑null (the concrete types are not part of the contract)
        Class<?> roClass = defaultOptions.getClass();

        Field arrayFactoryField = roClass.getDeclaredField("arrayFactory");
        arrayFactoryField.setAccessible(true);
        assertNotNull("Default arrayFactory should be set", arrayFactoryField.get(defaultOptions));

        Field convertableFactoryField = roClass.getDeclaredField("convertableFactory");
        convertableFactoryField.setAccessible(true);
        assertNotNull("Default convertableFactory should be set", convertableFactoryField.get(defaultOptions));

        Field enumClassFactoryField = roClass.getDeclaredField("enumClassFactory");
        enumClassFactoryField.setAccessible(true);
        assertNotNull("Default enumClassFactory should be set", enumClassFactoryField.get(defaultOptions));

        Field throwableFactoryField = roClass.getDeclaredField("throwableFactory");
        throwableFactoryField.setAccessible(true);
        assertNotNull("Default throwableFactory should be set", throwableFactoryField.get(defaultOptions));

        Field injectorFactoryField = roClass.getDeclaredField("injectorFactory");
        injectorFactoryField.setAccessible(true);
        assertNotNull("Default injectorFactory should be set", injectorFactoryField.get(defaultOptions));

        Field metaFactoryField = roClass.getDeclaredField("metaFactory");
        metaFactoryField.setAccessible(true);
        assertNotNull("Default metaFactory should be set", metaFactoryField.get(defaultOptions));

        // ----- custom build --------------------------------------------------
        // Create mocks / custom instances for all configurable parts
        ArrayFactory customArrayFactory = Mockito.spy(new ArrayFactory());
        ConvertableFactory customConvertableFactory = Mockito.spy(new ConvertableFactory());
        EnumClassFactory customEnumFactory = Mockito.spy(new EnumClassFactory());
        ThrowableFactory customThrowableFactory = Mockito.spy(new ThrowableFactory());
        InjectorFactory customInjectorFactory = Mockito.spy(new InjectorFactory());
        MetaUtils customMetaFactory = Mockito.spy(new MetaUtils());
        FieldFilter customFilter = Mockito.mock(FieldFilter.class);

        // Build with the custom objects
        ReadOptions customOptions = new ReadOptionsBuilder()
                .withArrayFactory(customArrayFactory)
                .withConvertableFactory(customConvertableFactory)
                .withEnumClassFactory(customEnumFactory)
                .withThrowableFactory(customThrowableFactory)
                .withInjectorFactory(customInjectorFactory)
                .withMetaFactory(customMetaFactory)
                .withFieldFilters(Collections.singletonList(customFilter))
                .build();

        // Verify that the custom objects are the ones stored inside the built ReadOptions
        assertSame("Custom arrayFactory should be stored", customArrayFactory,
                arrayFactoryField.get(customOptions));

        assertSame("Custom convertableFactory should be stored", customConvertableFactory,
                convertableFactoryField.get(customOptions));

        assertSame("Custom enumClassFactory should be stored", customEnumFactory,
                enumClassFactoryField.get(customOptions));

        assertSame("Custom throwableFactory should be stored", customThrowableFactory,
                throwableFactoryField.get(customOptions));

        assertSame("Custom injectorFactory should be stored", customInjectorFactory,
                injectorFactoryField.get(customOptions));

        assertSame("Custom metaFactory should be stored", customMetaFactory,
                metaFactoryField.get(customOptions));

        // Verify field filter list
        Field fieldFiltersField = roClass.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) fieldFiltersField.get(customOptions);
        assertNotNull("Field filter list should not be null", filters);
        assertEquals("Exactly one custom filter should be present", 1, filters.size());
        assertSame("The custom filter should be stored", customFilter, filters.get(0));
    }
}
