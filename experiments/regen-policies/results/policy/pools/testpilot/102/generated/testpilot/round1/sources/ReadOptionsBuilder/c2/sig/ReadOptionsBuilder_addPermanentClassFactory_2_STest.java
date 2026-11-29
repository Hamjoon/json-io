package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    // a simple dummy class used only for the test
    private static class Dummy {}

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock factory and obtain the private static map
        // that holds the permanent factories inside JsonReader.
        // -----------------------------------------------------------------
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);

        // JsonReader holds a private static field named "classFactories"
        Field factoriesField = JsonReader.class.getDeclaredField("classFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactories =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(null);

        // Preserve any existing entry for Dummy so we can restore it later
        JsonReader.ClassFactory original = classFactories.remove(Dummy.class);

        try {
            // -----------------------------------------------------------------
            // Act – register the mock factory as a permanent factory for Dummy
            // -----------------------------------------------------------------
            ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, mockFactory);

            // -----------------------------------------------------------------
            // Assert – the map now contains the entry and the stored factory is
            // exactly the mock we supplied.
            // -----------------------------------------------------------------
            assertTrue("Permanent factory map should contain Dummy class",
                    classFactories.containsKey(Dummy.class));
            assertSame("Stored factory must be the mock we added",
                    mockFactory, classFactories.get(Dummy.class));
        } finally {
            // -----------------------------------------------------------------
            // Cleanup – restore the original state of the static map
            // -----------------------------------------------------------------
            if (original != null) {
                classFactories.put(Dummy.class, original);
            } else {
                classFactories.remove(Dummy.class);
            }
        }
    }
}
