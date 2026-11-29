package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link Resolver#createInstanceUsingClassFactory(Class, JsonReader.JsonObject)}.
 *
 * The original test failed because the inner classes {@code JsonReader.Options},
 * {@code JsonReader.ClassFactory} and {@code JsonReader.JsonObject} are package‑private
 * and therefore cannot be imported directly.  The test now uses reflection to obtain
 * those classes and creates Mockito mocks for them.  It also creates a real
 * {@code Resolver} instance via a Mockito spy (the class is abstract) and injects
 * the mocked {@code Options} into the private {@code readOptions} field.
 *
 * The test covers the two branches of {@code createInstanceUsingClassFactory}:
 * <ul>
 *   <li>when the factory reports the object is final – the method should call
 *       {@code JsonObject.setFinishedTarget(...)} and return its result;</li>
 *   <li>when the factory reports the object is not final – the method should call
 *       {@code JsonObject.setTarget(...)} and return its result.</li>
 * </ul>
 */
public class Resolver_createInstanceUsingClassFactory_13_SBTest {

    /** Simple dummy class used as the target type for the factory. */
    static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare reflective handles for the package‑private inner classes
        // -----------------------------------------------------------------
        Class<?> optionsClass      = Class.forName("com.cedarsoftware.io.JsonReader$Options");
        Class<?> classFactoryClass = Class.forName("com.cedarsoftware.io.JsonReader$ClassFactory");
        Class<?> jsonObjectClass   = Class.forName("com.cedarsoftware.io.JsonReader$JsonObject");

        // -----------------------------------------------------------------
        // 2. Mock the JsonReader (only needed for the Resolver constructor)
        // -----------------------------------------------------------------
        JsonReader jsonReader = Mockito.mock(JsonReader.class);

        // -----------------------------------------------------------------
        // 3. Create a real Resolver instance via a Mockito spy (Resolver is abstract)
        // -----------------------------------------------------------------
        Resolver resolver = Mockito.mock(
                Resolver.class,
                Mockito.withSettings()
                        .useConstructor(jsonReader)          // call the real constructor
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS) // use real methods unless stubbed
        );

        // -----------------------------------------------------------------
        // 4. Helper method to inject a mocked Options into the private field
        // -----------------------------------------------------------------
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);

        // -----------------------------------------------------------------
        // 5. Common test data
        // -----------------------------------------------------------------
        final Object target = new Object(); // the instance the factory will create

        // -----------------------------------------------------------------
        // Scenario 1 – factory says the object is final
        // -----------------------------------------------------------------
        // 5.1 Mock ClassFactory (final = true)
        Object classFactoryFinal = Mockito.mock(classFactoryClass, invocation -> {
            String m = invocation.getMethod().getName();
            if ("isObjectFinal".equals(m)) {
                return Boolean.TRUE;
            }
            if ("newInstance".equals(m)) {
                // signature: newInstance(Class, JsonObject, Resolver)
                return target;
            }
            return null;
        });

        // 5.2 Mock Options to return the above ClassFactory
        Object optionsFinal = Mockito.mock(optionsClass, invocation -> {
            if ("getClassFactory".equals(invocation.getMethod().getName())) {
                return classFactoryFinal;
            }
            return null;
        });

        // 5.3 Mock JsonObject – return a distinct value for setFinishedTarget
        Object jsonObjFinal = Mockito.mock(jsonObjectClass, invocation -> {
            String m = invocation.getMethod().getName();
            if ("setFinishedTarget".equals(m)) {
                // arguments: (Object target, boolean isFinal)
                return "finishedResult";
            }
            return null;
        });

        // inject the mocked Options
        readOptionsField.set(resolver, optionsFinal);

        // invoke the method under test via reflection
        Method createMethod = Resolver.class.getDeclaredMethod(
                "createInstanceUsingClassFactory",
                Class.class,
                jsonObjectClass
        );
        Object resultFinal = createMethod.invoke(resolver, Dummy.class, jsonObjFinal);

        assertEquals("finishedResult", resultFinal);

        // -----------------------------------------------------------------
        // Scenario 2 – factory says the object is NOT final
        // -----------------------------------------------------------------
        // 6.1 Mock ClassFactory (final = false)
        Object classFactoryNotFinal = Mockito.mock(classFactoryClass, invocation -> {
            String m = invocation.getMethod().getName();
            if ("isObjectFinal".equals(m)) {
                return Boolean.FALSE;
            }
            if ("newInstance".equals(m)) {
                return target;
            }
            return null;
        });

        // 6.2 Mock Options to return the new ClassFactory
        Object optionsNotFinal = Mockito.mock(optionsClass, invocation -> {
            if ("getClassFactory".equals(invocation.getMethod().getName())) {
                return classFactoryNotFinal;
            }
            return null;
        });

        // 6.3 Mock JsonObject – return a distinct value for setTarget
        Object jsonObjNotFinal = Mockito.mock(jsonObjectClass, invocation -> {
            if ("setTarget".equals(invocation.getMethod().getName())) {
                return "normalResult";
            }
            return null;
        });

        // inject the new Options mock
        readOptionsField.set(resolver, optionsNotFinal);

        // invoke again
        Object resultNotFinal = createMethod.invoke(resolver, Dummy.class, jsonObjNotFinal);

        assertEquals("normalResult", resultNotFinal);
    }
}
