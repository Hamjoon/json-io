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

    /** Minimal concrete {@link InjectorFactory} so we can pass a class object to the builder. */
    private static class TestInjectorFactory extends InjectorFactory {
        @Override
        public Object inject(Object target) {
            return target;
        }
    }

    @Test
    public void testBuild() throws Exception {
        // ----- default build -------------------------------------------------
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertNotNull("Default ReadOptions must not be null", defaultOptions);

        Class<?> roClass = defaultOptions.getClass();

        // Verify that default factories are non‑null (the concrete types are not part of the contract)
        for (String name : new String[]{
                "arrayFactory",
                "convertableFactory",
                "enumClassFactory",
                "throwableFactory",
                "injectorFactory",
                "metaFactory"}) {
            Field f = roClass.getDeclaredField(name);
            f.setAccessible(true);
            assertNotNull("Default " + name + " should be set", f.get(defaultOptions));
        }

        // ----- custom build --------------------------------------------------
        // Builder expects Class objects, not instances.
        Class<? extends ArrayFactory> customArrayFactory = ArrayFactory.class;
        Class<? extends ConvertableFactory> customConvertableFactory = ConvertableFactory.class;
        Class<? extends EnumClassFactory> customEnumFactory = EnumClassFactory.class;
        Class<? extends ThrowableFactory> customThrowableFactory = ThrowableFactory.class;
        Class<? extends InjectorFactory> customInjectorFactory = TestInjectorFactory.class;
        Class<?> customMetaFactory = MetaUtils.class; // MetaUtils is a utility class with a private ctor
        FieldFilter customFilter = Mockito.mock(FieldFilter.class);

        ReadOptions customOptions = new ReadOptionsBuilder()
                .withArrayFactory(customArrayFactory)
                .withConvertableFactory(customConvertableFactory)
                .withEnumClassFactory(customEnumFactory)
                .withThrowableFactory(customThrowableFactory)
                .withInjectorFactory(customInjectorFactory)
                .withMetaFactory(customMetaFactory)
                .withFieldFilters(Collections.singletonList(customFilter))
                .build();

        // Verify that the custom class objects are stored inside the built ReadOptions
        Field arrayFactoryField = roClass.getDeclaredField("arrayFactory");
        arrayFactoryField.setAccessible(true);
        assertSame("Custom arrayFactory should be stored", customArrayFactory,
                arrayFactoryField.get(customOptions));

        Field convertableFactoryField = roClass.getDeclaredField("convertableFactory");
        convertableFactoryField.setAccessible(true);
        assertSame("Custom convertableFactory should be stored", customConvertableFactory,
                convertableFactoryField.get(customOptions));

        Field enumClassFactoryField = roClass.getDeclaredField("enumClassFactory");
        enumClassFactoryField.setAccessible(true);
        assertSame("Custom enumClassFactory should be stored", customEnumFactory,
                enumClassFactoryField.get(customOptions));

        Field throwableFactoryField = roClass.getDeclaredField("throwableFactory");
        throwableFactoryField.setAccessible(true);
        assertSame("Custom throwableFactory should be stored", customThrowableFactory,
                throwableFactoryField.get(customOptions));

        Field injectorFactoryField = roClass.getDeclaredField("injectorFactory");
        injectorFactoryField.setAccessible(true);
        assertSame("Custom injectorFactory should be stored", customInjectorFactory,
                injectorFactoryField.get(customOptions));

        Field metaFactoryField = roClass.getDeclaredField("metaFactory");
        metaFactoryField.setAccessible(true);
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
