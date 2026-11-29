package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBTest {

    // simple class used only to obtain a Field instance for testing
    private static class Dummy {
        public String myField;
    }

    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – obtain the Field object we will pass to the factory
        // -----------------------------------------------------------------
        Field field = Dummy.class.getDeclaredField("myField");

        // -----------------------------------------------------------------
        // Arrange – prepare a non‑standard name mapping for the field
        // -----------------------------------------------------------------
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myField", "customSetter");               // mapping overrides default name
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(Dummy.class, fieldMap);

        // -----------------------------------------------------------------
        // Arrange – mock the static Injector.create(...) method
        // -----------------------------------------------------------------
        MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class);
        Injector injectorFromMapping = Mockito.mock(Injector.class);
        Injector injectorFromDefault = Mockito.mock(Injector.class);

        // when the factory asks for the mapped method name
        mockedInjector.when(() -> Injector.create(field, "customSetter", "uniqueMapped"))
                      .thenReturn(injectorFromMapping);
        // when the factory falls back to the generated setter name
        mockedInjector.when(() -> Injector.create(field, "setMyField", "uniqueDefault"))
                      .thenReturn(injectorFromDefault);

        MethodInjectorFactory factory = new MethodInjectorFactory();

        // -----------------------------------------------------------------
        // Act – case 1: mapping is present
        // -----------------------------------------------------------------
        Injector resultMapped = factory.createInjector(field, nonStandardNames, "uniqueMapped");

        // -----------------------------------------------------------------
        // Act – case 2: no mapping (empty map) – should use generated setter name
        // -----------------------------------------------------------------
        Injector resultDefault = factory.createInjector(field,
                                                        Collections.emptyMap(),
                                                        "uniqueDefault");

        // -----------------------------------------------------------------
        // Assert – verify that the correct Injector instances are returned
        // -----------------------------------------------------------------
        assertSame("Injector should be the one returned for the mapped method", injectorFromMapping, resultMapped);
        assertSame("Injector should be the one returned for the default method", injectorFromDefault, resultDefault);

        // -----------------------------------------------------------------
        // Verify – ensure Injector.create was called with the expected arguments
        // -----------------------------------------------------------------
        mockedInjector.verify(() -> Injector.create(field, "customSetter", "uniqueMapped"));
        mockedInjector.verify(() -> Injector.create(field, "setMyField", "uniqueDefault"));
        mockedInjector.verifyNoMoreInteractions();

        // Clean up the static mock
        mockedInjector.close();
    }
}
