package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.Options;          // <-- corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
 */
public class Resolver_createInstanceUsingClassFactory_13_SBDTest {

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Dummy class to be instantiated via the ClassFactory
        class Dummy {}

        // The object that the mock ClassFactory will return
        Object createdInstance = new Object();

        // Mock JsonObject – we only need the two mutator methods
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.setFinishedTarget(createdInstance, true))
               .thenReturn("finishedResult");
        Mockito.when(jsonObj.setTarget(createdInstance))
               .thenReturn("targetResult");

        // Mock ClassFactory – returns the createdInstance and can be toggled
        ClassFactory classFactory = Mockito.mock(ClassFactory.class);
        Mockito.when(classFactory.newInstance(Dummy.class, jsonObj, Mockito.any(Resolver.class)))
               .thenReturn(createdInstance);

        // Mock Options (formerly ReadOptions) – supplies the ClassFactory for Dummy.class
        Options readOptions = Mockito.mock(Options.class);
        Mockito.when(readOptions.getClassFactory(Dummy.class)).thenReturn(classFactory);

        // Create a real (anonymous) Resolver and inject the mocked Options via reflection
        Resolver resolver = new Resolver() {};   // Resolver is abstract, so use an anonymous subclass
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, readOptions);

        // ----- Act & Assert – isObjectFinal == true -------------------------
        Mockito.when(classFactory.isObjectFinal()).thenReturn(true);
        Object resultWhenFinal = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObj);
        assertEquals("finishedResult", resultWhenFinal);

        // ----- Act & Assert – isObjectFinal == false ------------------------
        Mockito.when(classFactory.isObjectFinal()).thenReturn(false);
        // Change the stubbed return to differentiate the second call
        Mockito.when(jsonObj.setTarget(createdInstance)).thenReturn("targetResult2");
        Object resultWhenNotFinal = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObj);
        assertEquals("targetResult2", resultWhenNotFinal);
    }
}
