package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassFactory;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Resolver_createInstanceUsingClassFactory_12_SDTest {

    @Test
    public void testCreateInstanceUsingClassFactory() {
        // ----- arrange -------------------------------------------------------
        // a simple POJO to be instantiated via a ClassFactory
        class MyClass { }

        @SuppressWarnings("unchecked")
        ClassFactory<MyClass> factory = Mockito.mock(ClassFactory.class);
        MyClass created = new MyClass();

        // the factory should return the prepared instance and claim the object is final
        Mockito.when(factory.newInstance(MyClass.class)).thenReturn(created);
        Mockito.when(factory.isObjectFinal()).thenReturn(true);

        // register the factory with Resolver (static registration)
        Resolver.addClassFactory(MyClass.class, factory);

        JsonObject json = new JsonObject();   // the JsonObject that will be marked finished

        try {
            // ----- act ---------------------------------------------------------
            Resolver resolver = new Resolver();
            Object result = resolver.createInstanceUsingClassFactory(MyClass.class, json);

            // ----- assert ------------------------------------------------------
            // the instance returned must be the one produced by the factory
            assertSame("Resolver should return the instance created by the ClassFactory",
                    created, result);

            // because the factory reports the object as final, the JsonObject must be marked finished
            assertTrue("JsonObject should be marked finished when the factory creates a final object",
                    json.isFinished());
        } finally {
            // ----- cleanup ------------------------------------------------------
            // remove the factory registration so other tests are not affected
            Resolver.removeClassFactory(MyClass.class);
        }
    }
}
