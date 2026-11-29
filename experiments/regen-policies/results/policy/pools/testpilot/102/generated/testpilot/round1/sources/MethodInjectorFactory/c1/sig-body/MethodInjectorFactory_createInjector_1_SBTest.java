package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBTest {

    // Simple class used only to obtain a Field instance for testing.
    private static class Dummy {
        private String myField;
    }

    @Test
    public void testCreateInjector() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – obtain the Field object we will pass to the factory.
        // --------------------------------------------------------------------
        Field field = Dummy.class.getDeclaredField("myField");
        String uniqueName = "unique-id-123";

        // --------------------------------------------------------------------
        // Scenario 1 – a non‑standard name mapping exists.
        // --------------------------------------------------------------------
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myField", "customSetter");
        nonStandardNames.put(Dummy.class, fieldMap);

        // Mock the static Injector.create(...) method.
        try (MockedStatic<Injector> injectorMock = Mockito.mockStatic(Injector.class)) {
            Injector expectedInjector = Mockito.mock(Injector.class);
            injectorMock.when(() -> Injector.create(field, "customSetter", uniqueName))
                        .thenReturn(expectedInjector);

            MethodInjectorFactory factory = new MethodInjectorFactory();
            Injector actualInjector = factory.createInjector(field, nonStandardNames, uniqueName);

            // Verify that the factory returned the mock we configured.
            assertSame("Injector should be the one returned by the static factory method",
                       expectedInjector, actualInjector);
        }

        // --------------------------------------------------------------------
        // Scenario 2 – no mapping, so the default setter name is used.
        // --------------------------------------------------------------------
        Map<Class<?>, Map<String, String>> emptyNonStandardNames = new HashMap<>();

        try (MockedStatic<Injector> injectorMock = Mockito.mockStatic(Injector.class)) {
            Injector expectedInjector = Mockito.mock(Injector.class);
            // Default setter name for "myField" is "setMyField"
            injectorMock.when(() -> Injector.create(field, "setMyField", uniqueName))
                        .thenReturn(expectedInjector);

            MethodInjectorFactory factory = new MethodInjectorFactory();
            Injector actualInjector = factory.createInjector(field, emptyNonStandardNames, uniqueName);

            assertSame("When no mapping exists, the default setter name should be used",
                       expectedInjector, actualInjector);
        }
    }
}
