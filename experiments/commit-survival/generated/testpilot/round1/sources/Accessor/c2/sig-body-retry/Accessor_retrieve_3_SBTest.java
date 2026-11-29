package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Accessor_retrieve_3_SBTest {

    @Test
    public void testRetrieve() throws Exception {
        // ---------- 1. Field access when methodHandle is null ----------
        class FieldObj {
            public String value = "fieldValue";
        }
        FieldObj fieldObj = new FieldObj();

        // Accessor does not have a public no‑arg constructor; use the full‑arg constructor with dummy values
        Accessor accessor = new Accessor(null, null, null, null, false, false);

        // inject the Field instance
        Field accessorField = Accessor.class.getDeclaredField("field");
        accessorField.setAccessible(true);
        accessorField.set(accessor, FieldObj.class.getField("value"));

        // ensure methodHandle is null
        Field accessorMH = Accessor.class.getDeclaredField("methodHandle");
        accessorMH.setAccessible(true);
        accessorMH.set(accessor, null);

        Object fieldResult = accessor.retrieve(fieldObj);
        assertEquals("fieldValue", fieldResult);

        // ---------- 2. MethodHandle access when field is null ----------
        class MethodObj {
            public String getValue() { return "methodValue"; }
        }
        MethodObj methodObj = new MethodObj();

        // obtain a MethodHandle for getValue()
        Method getValueMethod = MethodObj.class.getMethod("getValue");
        MethodHandle mh = MethodHandles.lookup().unreflect(getValueMethod);

        // inject the MethodHandle and clear the field
        accessorField.set(accessor, null);
        accessorMH.set(accessor, mh);

        Object methodResult = accessor.retrieve(methodObj);
        assertEquals("methodValue", methodResult);

        // ---------- 3. Exception handling – MethodHandle throws ----------
        class ExplodeObj {
            public String explode() { throw new RuntimeException("boom"); }
        }
        ExplodeObj explodeObj = new ExplodeObj();

        Method explodeMethod = ExplodeObj.class.getMethod("explode");
        MethodHandle explodeMH = MethodHandles.lookup().unreflect(explodeMethod);

        accessorMH.set(accessor, explodeMH);
        // field remains null

        Object exceptionResult = accessor.retrieve(explodeObj);
        assertNull("When the MethodHandle throws, retrieve should return null", exceptionResult);
    }
}
