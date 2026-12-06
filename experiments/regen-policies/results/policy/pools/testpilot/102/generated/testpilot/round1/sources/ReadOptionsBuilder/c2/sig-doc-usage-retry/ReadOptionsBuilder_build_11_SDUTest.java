package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create concrete factories, injector and field filter
        // ArrayFactory requires the component type of the array it will create.
        // Using Object[].class satisfies the generic requirement without affecting the test logic.
        ArrayFactory arrayFactory = new ArrayFactory(Object[].class);
        ThrowableFactory throwableFactory = new ThrowableFactory();
        Injector stringInjector = Mockito.mock(Injector.class);
        FieldFilter enumFilter = new EnumFieldFilter();

        // Act – build the ReadOptions with the builder
        ReadOptions options = new ReadOptionsBuilder()
                .addFactory(ArrayFactory.class, arrayFactory)
                .addFactory(ThrowableFactory.class, throwableFactory)
                .addInjector(String.class, stringInjector)
                .addFieldFilter(enumFilter)
                .returnAsJsonObjects()
                .build();

        // Assert – the options object is not null
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to verify the internal state of the built ReadOptions
        Class<?> roClass = options.getClass();

        // factories
        Field factoriesField = roClass.getDeclaredField("factories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> factories = (Map<Class<?>, Object>) factoriesField.get(options);
        assertEquals("There should be exactly 2 factories registered", 2, factories.size());
        assertSame("ArrayFactory should be registered", arrayFactory, factories.get(ArrayFactory.class));
        assertSame("ThrowableFactory should be registered", throwableFactory, factories.get(ThrowableFactory.class));

        // injectors
        Field injectorsField = roClass.getDeclaredField("injectors");
        injectorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Injector> injectors = (Map<Class<?>, Injector>) injectorsField.get(options);
        assertEquals("There should be exactly 1 injector registered", 1, injectors.size());
        assertSame("String injector should be registered", stringInjector, injectors.get(String.class));

        // field filters
        Field filtersField = roClass.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);
        assertEquals("There should be exactly 1 field filter registered", 1, filters.size());
        assertSame("EnumFieldFilter should be registered", enumFilter, filters.get(0));

        // returnAsJsonObjects flag
        Field returnJsonField = roClass.getDeclaredField("returnAsJsonObjects");
        returnJsonField.setAccessible(true);
        boolean returnAsJson = (boolean) returnJsonField.get(options);
        assertTrue("returnAsJsonObjects flag should be true", returnAsJson);
    }
}
