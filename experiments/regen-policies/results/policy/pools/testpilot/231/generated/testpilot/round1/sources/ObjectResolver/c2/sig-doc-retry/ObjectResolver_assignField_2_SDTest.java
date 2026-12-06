package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 */
public class ObjectResolver_assignField_2_SDTest {

    @Test
    public void testAssignField() {
        // ----- arrange -------------------------------------------------------
        // a JsonObject that mimics the internal map representation used by json‑io
        JsonObject json = new JsonObject();
        json.put("name", "hello world");

        // mock an Injector – we only need the set method (the signature in the library is set(Object target, Object value))
        Injector injector = Mockito.mock(Injector.class);
        // the Injector implementation will be asked for the field name via getField()
        // we stub getField() to return a dummy Field whose name is "name"
        java.lang.reflect.Field dummyField = Dummy.class.getDeclaredFields()[0];
        Mockito.when(injector.getField()).thenReturn(dummyField);

        // the ObjectResolver instance under test – it requires three collaborators
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // ----- act -----------------------------------------------------------
        // case 1: a non‑null rhs value – the injector should receive the value
        resolver.assignField(json, injector, "hello world");

        // ----- assert --------------------------------------------------------
        // verify that the injector's set method was called exactly once with the rhs value
        Mockito.verify(injector, Mockito.times(1)).set(Mockito.any(), Mockito.eq("hello world"));
        // also verify that the resolver asked the injector for the field (used to obtain the name)
        Mockito.verify(injector, Mockito.atLeastOnce()).getField();

        // ----- act (second scenario) ----------------------------------------
        // case 2: a null rhs value – the injector must NOT be asked to set anything
        Injector injectorNull = Mockito.mock(Injector.class);
        Mockito.when(injectorNull.getField()).thenReturn(dummyField);
        resolver.assignField(json, injectorNull, null);

        // ----- assert (second scenario) --------------------------------------
        // ensure that set was never invoked for a null rhs
        Mockito.verify(injectorNull, Mockito.never()).set(Mockito.any(), Mockito.any());
        // field lookup may still happen, but no set call should be made
        Mockito.verify(injectorNull, Mockito.atLeastOnce()).getField();
    }

    /** Simple dummy class used only to obtain a {@link java.lang.reflect.Field} named "name". */
    private static class Dummy {
        @SuppressWarnings("unused")
        private String name;
    }
}
