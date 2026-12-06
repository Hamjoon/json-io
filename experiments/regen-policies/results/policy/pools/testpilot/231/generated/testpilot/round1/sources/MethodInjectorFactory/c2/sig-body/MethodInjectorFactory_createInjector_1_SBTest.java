package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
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
        String uniqueName1 = "unique-1";

        // ----- Case 1: non‑standard name mapping is present -----
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myField", "customSetter");
        nonStandardNames.put(TestClass.class, fieldMap);

        MethodInjectorFactory factory = new MethodInjectorFactory();

        try (MockedStatic<Injector> mocked = Mockito.mockStatic(Injector.class)) {
            Injector mockInjector = Mockito.mock(Injector.class);
            mocked.when(() -> Injector.create(field, "customSetter", uniqueName1))
                   .thenReturn(mockInjector);

            Injector result = factory.createInjector(field, nonStandardNames, uniqueName1);

            assertSame("Injector should be the mock returned from Injector.create (custom mapping)",
                       mockInjector, result);
            mocked.verify(() -> Injector.create(field, "customSetter", uniqueName1));
        }

        // ----- Case 2: no mapping, default setter name is used -----
        String uniqueName2 = "unique-2";

        try (MockedStatic<Injector> mocked = Mockito.mockStatic(Injector.class)) {
            Injector mockInjector = Mockito.mock(Injector.class);
            String expectedMethod = "setMyField"; // default naming convention
            mocked.when(() -> Injector.create(field, expectedMethod, uniqueName2))
                   .thenReturn(mockInjector);

            Injector result = factory.createInjector(field, Collections.emptyMap(), uniqueName2);

            assertSame("Injector should be the mock returned from Injector.create (default naming)",
                       mockInjector, result);
            mocked.verify(() -> Injector.create(field, expectedMethod, uniqueName2));
        }
    }
}
