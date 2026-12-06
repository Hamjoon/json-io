package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
 */
public class Resolver_createInstanceUsingClassFactory_13_SBTest {

    /** Simple dummy class used as the target type for the factory. */
    static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonReader and its Options (which holds the ClassFactory map)
        JsonReader jsonReader = Mockito.mock(JsonReader.class);
        JsonReader.Options options = Mockito.mock(JsonReader.Options.class);
        JsonReader.ClassFactory classFactory = Mockito.mock(JsonReader.ClassFactory.class);
        JsonObject jsonObj = Mockito.mock(JsonObject.class);

        // Create a real Resolver instance (the constructor only needs a JsonReader)
        Resolver resolver = new Resolver(jsonReader);

        // Inject the mocked Options into the private field `readOptions` of Resolver
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, options);

        // Common stubbing: the Options returns our mocked ClassFactory for Dummy.class
        Mockito.when(options.getClassFactory(Dummy.class)).thenReturn(classFactory);

        // The factory will always return the same target object
        Object target = new Object();
        Mockito.when(classFactory.newInstance(Dummy.class, jsonObj, resolver)).thenReturn(target);

        // ----- Act & Assert – scenario 1: factory says object is final ----------
        Mockito.when(classFactory.isObjectFinal()).thenReturn(true);
        Mockito.when(jsonObj.setFinishedTarget(target, true)).thenReturn("finishedResult");

        Object resultWhenFinal = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObj);

        assertEquals("finishedResult", resultWhenFinal);
        Mockito.verify(jsonObj).setFinishedTarget(target, true);
        Mockito.verify(jsonObj, Mockito.never()).setTarget(Mockito.any());

        // Reset jsonObj interactions for the second scenario
        Mockito.reset(jsonObj);

        // ----- Act & Assert – scenario 2: factory says object is not final -----
        Mockito.when(classFactory.isObjectFinal()).thenReturn(false);
        Mockito.when(jsonObj.setTarget(target)).thenReturn("normalResult");

        Object resultWhenNotFinal = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObj);

        assertEquals("normalResult", resultWhenNotFinal);
        Mockito.verify(jsonObj).setTarget(target);
        Mockito.verify(jsonObj, Mockito.never()).setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
    }
}
