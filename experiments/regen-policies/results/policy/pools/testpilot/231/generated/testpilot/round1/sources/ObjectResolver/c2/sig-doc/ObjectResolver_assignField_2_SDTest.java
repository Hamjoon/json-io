package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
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

        // mock an Injector that pretends to work on a field called "name"
        Injector injector = Mockito.mock(Injector.class);
        Mockito.when(injector.getFieldName()).thenReturn("name");

        // the ObjectResolver instance under test
        ObjectResolver resolver = new ObjectResolver();

        // ----- act -----------------------------------------------------------
        // case 1: a non‑null rhs value – the injector should receive the value
        resolver.assignField(json, injector, "hello world");

        // ----- assert --------------------------------------------------------
        // verify that the injector's set method was called exactly once with the rhs value
        Mockito.verify(injector, Mockito.times(1)).set("hello world");
        // also verify that the resolver asked the injector for the field name
        Mockito.verify(injector, Mockito.atLeastOnce()).getFieldName();

        // ----- act (second scenario) ----------------------------------------
        // case 2: a null rhs value – the injector must NOT be asked to set anything
        Injector injectorNull = Mockito.mock(Injector.class);
        Mockito.when(injectorNull.getFieldName()).thenReturn("name");
        resolver.assignField(json, injectorNull, null);

        // ----- assert (second scenario) --------------------------------------
        // ensure that set was never invoked for a null rhs
        Mockito.verify(injectorNull, Mockito.never()).set(Mockito.any());
        // field name lookup may still happen, but no set call should be made
        Mockito.verify(injectorNull, Mockito.atLeastOnce()).getFieldName();
    }
}
