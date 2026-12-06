package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;

public class MethodInjectorFactory_createInjector_1_SBTest {

    @Test
    public void testCreateInjector() throws Exception {
        // ----- Setup a test class with a field -----
        class TestClass {
            public String myField;
        }
        Field field = TestClass.class.getDeclaredField("myField");
        String uniqueName = "uid";

        // ----- Scenario 1: non‑standard name mapping is present -----
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myField", "customSetter");
        nonStandardNames.put(TestClass.class, fieldMap);

        try (MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class)) {
            Injector expectedInjector = Mockito.mock(Injector.class);
            mockedInjector.when(() -> Injector.create(field, "customSetter", uniqueName))
                         .thenReturn(expectedInjector);

            InjectorFactory factory = new MethodInjectorFactory();
            Injector actualInjector = factory.createInjector(field, nonStandardNames, uniqueName);

            assertSame("Injector should be the one returned by the static factory method",
                       expectedInjector, actualInjector);
            mockedInjector.verify(() -> Injector.create(field, "customSetter", uniqueName));
        }

        // ----- Scenario 2: no mapping, default setter name is used -----
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        try (MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class)) {
            Injector expectedInjector = Mockito.mock(Injector.class);
            // default setter name is "set" + capitalized field name -> setMyField
            mockedInjector.when(() -> Injector.create(field, "setMyField", uniqueName))
                         .thenReturn(expectedInjector);

            InjectorFactory factory = new MethodInjectorFactory();
            Injector actualInjector = factory.createInjector(field, emptyMap, uniqueName);

            assertSame("Injector should be created with the default setter name when no mapping exists",
                       expectedInjector, actualInjector);
            mockedInjector.verify(() -> Injector.create(field, "setMyField", uniqueName));
        }
    }
}
