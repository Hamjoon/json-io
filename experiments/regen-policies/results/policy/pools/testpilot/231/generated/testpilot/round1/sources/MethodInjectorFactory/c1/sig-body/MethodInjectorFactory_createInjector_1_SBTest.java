package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;

public class MethodInjectorFactory_createInjector_1_SBTest {

    // Simple class used only for obtaining Field objects via reflection.
    private static class TestClass {
        public String myField;
        public int otherField;
    }

    @Test
    public void testCreateInjector() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // --------------------------------------------------------------------
        // Scenario 1 – a non‑standard name mapping exists for the field.
        // --------------------------------------------------------------------
        Field fieldWithMapping = TestClass.class.getDeclaredField("myField");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> classMap = new HashMap<>();
        classMap.put("myField", "customSetter");
        nonStandardNames.put(TestClass.class, classMap);
        String uniqueName1 = "uid-1";

        Injector mockInjector1 = Mockito.mock(Injector.class);
        try (MockedStatic<Injector> mocked = Mockito.mockStatic(Injector.class)) {
            mocked.when(() -> Injector.create(fieldWithMapping, "customSetter", uniqueName1))
                   .thenReturn(mockInjector1);

            Injector result1 = factory.createInjector(fieldWithMapping, nonStandardNames, uniqueName1);

            // Verify that the factory returned the mock we configured.
            assertSame(mockInjector1, result1);
            // Verify that Injector.create was called with the expected arguments.
            mocked.verify(() -> Injector.create(fieldWithMapping, "customSetter", uniqueName1));
        }

        // --------------------------------------------------------------------
        // Scenario 2 – no mapping exists; the default setter name is used.
        // --------------------------------------------------------------------
        Field fieldWithoutMapping = TestClass.class.getDeclaredField("otherField");
        // Empty map – no custom name for this field.
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        String uniqueName2 = "uid-2";

        // Expected default setter name: "set" + capitalised field name.
        String expectedDefaultMethod = "setOtherField";

        Injector mockInjector2 = Mockito.mock(Injector.class);
        try (MockedStatic<Injector> mocked = Mockito.mockStatic(Injector.class)) {
            mocked.when(() -> Injector.create(fieldWithoutMapping, expectedDefaultMethod, uniqueName2))
                   .thenReturn(mockInjector2);

            Injector result2 = factory.createInjector(fieldWithoutMapping, emptyMap, uniqueName2);

            assertSame(mockInjector2, result2);
            mocked.verify(() -> Injector.create(fieldWithoutMapping, expectedDefaultMethod, uniqueName2));
        }
    }
}
