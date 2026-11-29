package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonValue_getRawTypeName_14_STest {

    /** Simple concrete subclass so we can instantiate the abstract JsonValue. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public void write(JsonWriter writer) throws IOException {
            // no‑op for testing
        }

        @Override
        public void read(JsonReader reader) throws IOException {
            // no‑op for testing
        }
    }

    /** Helper to set the protected/ package‑private `type` field via reflection. */
    private static void setType(JsonValue jv, Type type) throws Exception {
        Field f = JsonValue.class.getDeclaredField("type");
        f.setAccessible(true);
        f.set(jv, type);
    }

    /** Dummy class used only to obtain generic Type instances via reflection. */
    private static class Dummy {
        public java.util.ArrayList<String> arrayList;
        public java.lang.Integer integer;
    }

    @Test
    public void testGetRawTypeName() throws Exception {
        // Case 1: type contains generic parameters – raw type should be stripped.
        JsonValue generic = new TestJsonValue();
        Type genericType = Dummy.class.getDeclaredField("arrayList").getGenericType(); // ArrayList<String>
        setType(generic, genericType);
        assertEquals("java.util.ArrayList", generic.getRawTypeName());

        // Case 2: type without generics – raw type should be returned unchanged.
        JsonValue simple = new TestJsonValue();
        Type simpleType = Dummy.class.getDeclaredField("integer").getGenericType(); // Integer
        setType(simple, simpleType);
        assertEquals("java.lang.Integer", simple.getRawTypeName());

        // Case 3: null type – method should return null rather than throwing.
        JsonValue nullType = new TestJsonValue();
        setType(nullType, null);
        assertNull(nullType.getRawTypeName());
    }
}
