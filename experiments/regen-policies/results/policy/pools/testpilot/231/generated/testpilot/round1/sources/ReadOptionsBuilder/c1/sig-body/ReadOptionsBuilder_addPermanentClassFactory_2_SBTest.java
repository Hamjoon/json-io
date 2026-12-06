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
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_SBTest {

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Obtain the private static map that holds the permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Ensure a clean state before the test
        factories.clear();

        // First factory registration
        JsonReader.ClassFactory factory1 = Mockito.mock(JsonReader.ClassFactory.class);
        ReadOptionsBuilder.addPermanentClassFactory(String.class, factory1);

        // Verify that the map now contains the entry with the first factory
        assertThat("Map should contain the key after first registration",
                factories.containsKey(String.class), Matchers.is(true));
        assertThat("Factory associated with String.class should be factory1",
                factories.get(String.class), Matchers.sameInstance(factory1));

        // Second factory registration for the same class (should replace the previous one)
        JsonReader.ClassFactory factory2 = Mockito.mock(JsonReader.ClassFactory.class);
        ReadOptionsBuilder.addPermanentClassFactory(String.class, factory2);

        // Verify that the entry has been replaced
        assertThat("Map should still contain the key after second registration",
                factories.containsKey(String.class), Matchers.is(true));
        assertThat("Factory associated with String.class should now be factory2",
                factories.get(String.class), Matchers.sameInstance(factory2));

        // Clean up after test to avoid side‑effects on other tests
        factories.clear();
    }
}
