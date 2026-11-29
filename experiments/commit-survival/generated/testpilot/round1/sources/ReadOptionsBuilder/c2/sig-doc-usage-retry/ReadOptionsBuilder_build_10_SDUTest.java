package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SDUTest {

    /**
     * Helper that returns the first field in {@code clazz} whose type is assignable from {@code type}.
     * The returned field is made accessible.
     */
    private static Field findFieldOfType(Class<?> clazz, Class<?> type) {
        for (Field f : clazz.getDeclaredFields()) {
            if (type.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        return null;
    }

    @Test
    public void testBuild() throws Exception {
        // Arrange – create mocks for the configurable components
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        Injector mockInjector = Mockito.mock(Injector.class);
        ClassLoader customClassLoader = new ClassLoader() {};

        // Act – configure the builder and build the ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .fieldFilter(mockFilter)
                .injector(mockInjector)
                .classLoader(customClassLoader);

        Object readOptions = builder.build();   // the concrete type is ReadOptions (package‑private)

        // Assert – the built object is not null
        assertNotNull("build() must return a non‑null ReadOptions instance", readOptions);

        // Verify that the FieldFilter supplied to the builder is stored in the result
        Field filterField = findFieldOfType(readOptions.getClass(), FieldFilter.class);
        assertNotNull("ReadOptions should contain a FieldFilter field", filterField);
        Object filterValue = filterField.get(readOptions);
        assertSame("The FieldFilter in ReadOptions must be the one supplied to the builder",
                mockFilter, filterValue);

        // Verify that the Injector supplied to the builder is stored in the result
        Field injectorField = findFieldOfType(readOptions.getClass(), Injector.class);
        assertNotNull("ReadOptions should contain an Injector field", injectorField);
        Object injectorValue = injectorField.get(readOptions);
        assertSame("The Injector in ReadOptions must be the one supplied to the builder",
                mockInjector, injectorValue);

        // Verify that the custom ClassLoader is stored
        Field clField = findFieldOfType(readOptions.getClass(), ClassLoader.class);
        assertNotNull("ReadOptions should contain a ClassLoader field", clField);
        Object clValue = clField.get(readOptions);
        assertSame("The ClassLoader in ReadOptions must be the one supplied to the builder",
                customClassLoader, clValue);
    }
}
