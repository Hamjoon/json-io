package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_STest {

    @Test
    public void testBuild() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a ReadOptionsBuilder and configure it with a variety of
        //    options (factories, injectors, field filters and MetaUtils).
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // factories
        ArrayFactory<int[]> arrayFactory = new ArrayFactory<>(int[].class);
        ConvertableFactory<String> stringFactory = new ConvertableFactory<>(String.class);
        ThrowableFactory throwableFactory = new ThrowableFactory();
        EnumClassFactory enumFactory = new EnumClassFactory();

        // use reflection to stay independent of the exact method signatures
        Method withFactory = builder.getClass().getMethod("withFactory", Class.class, Object.class);
        withFactory.invoke(builder, int[].class, arrayFactory);
        withFactory.invoke(builder, String.class, stringFactory);
        withFactory.invoke(builder, Throwable.class, throwableFactory);
        withFactory.invoke(builder, Enum.class, enumFactory);

        // injector – use a simple anonymous implementation of Injector
        Injector injector = new Injector() {
            @Override
            public void inject(Object target, Object value, Field field) {
                // no‑op for test purposes
            }
        };
        Method withInjector = builder.getClass().getMethod("withInjector", Injector.class);
        withInjector.invoke(builder, injector);

        // field filters
        FieldFilter enumFilter = new EnumFieldFilter();
        FieldFilter staticFilter = new StaticFieldFilter();
        Method withFieldFilter = builder.getClass().getMethod("withFieldFilter", FieldFilter.class);
        withFieldFilter.invoke(builder, enumFilter);
        withFieldFilter.invoke(builder, staticFilter);

        // MetaUtils – obtain the public singleton instance
        MetaUtils meta = MetaUtils.getInstance();
        Method withMeta = builder.getClass().getMethod("withMetaUtils", MetaUtils.class);
        withMeta.invoke(builder, meta);

        // -----------------------------------------------------------------
        // 2. Build the ReadOptions instance.
        // -----------------------------------------------------------------
        Method buildMethod = builder.getClass().getMethod("build");
        Object readOptions = buildMethod.invoke(builder);
        assertNotNull("ReadOptions should not be null", readOptions);

        // -----------------------------------------------------------------
        // 3. Verify that the options contain the data we supplied.
        // -----------------------------------------------------------------
        // 3a. Factories map
        Field factoriesField = readOptions.getClass().getDeclaredField("factories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> factories = (Map<Class<?>, Object>) factoriesField.get(readOptions);
        assertNotNull("Factories map should be present", factories);
        assertTrue("ArrayFactory should be registered", factories.get(int[].class) == arrayFactory);
        assertTrue("String ConvertableFactory should be registered", factories.get(String.class) == stringFactory);
        assertTrue("ThrowableFactory should be registered", factories.get(Throwable.class) == throwableFactory);
        assertTrue("EnumClassFactory should be registered", factories.get(Enum.class) == enumFactory);

        // 3b. Injector collection
        Field injectorsField = readOptions.getClass().getDeclaredField("injectors");
        injectorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Injector> injectors = (Collection<Injector>) injectorsField.get(readOptions);
        assertNotNull("Injectors collection should be present", injectors);
        assertTrue("Our injector should be present", injectors.contains(injector));

        // 3c. Field filter collection
        Field filtersField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<FieldFilter> filters = (Collection<FieldFilter>) filtersField.get(readOptions);
        assertNotNull("FieldFilters collection should be present", filters);
        assertTrue("EnumFieldFilter should be present", filters.contains(enumFilter));
        assertTrue("StaticFieldFilter should be present", filters.contains(staticFilter));

        // 3d. MetaUtils instance
        Field metaField = readOptions.getClass().getDeclaredField("metaUtils");
        metaField.setAccessible(true);
        MetaUtils metaFromOptions = (MetaUtils) metaField.get(readOptions);
        assertSame("MetaUtils instance should be the one we supplied", meta, metaFromOptions);
    }
}
