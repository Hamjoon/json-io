package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonObject_isMap_2_SBTest {

    @Test
    public void testIsMap() throws Exception {
        // Create a JsonObject instance (any non‑null target is acceptable for the constructor)
        JsonObject jsonObject = new JsonObject(new Object());

        // Access the private fields that influence isMap()
        Field targetField = JsonObject.class.getDeclaredField("target");
        Field typeField   = JsonObject.class.getDeclaredField("type");
        targetField.setAccessible(true);
        typeField.setAccessible(true);

        // 1️⃣ target is a Map → isMap() must be true
        targetField.set(jsonObject, new HashMap<>());
        typeField.set(jsonObject, null);
        assertTrue("When target is a Map, isMap() should return true", jsonObject.isMap());

        // 2️⃣ target is NOT a Map but type is Map.class → isMap() must be true
        targetField.set(jsonObject, new Object());
        typeField.set(jsonObject, Map.class);
        assertTrue("When type is Map.class, isMap() should return true", jsonObject.isMap());

        // 3️⃣ Neither target nor type indicate a Map → isMap() must be false
        targetField.set(jsonObject, new Object());
        typeField.set(jsonObject, String.class);
        assertFalse("When neither target nor type are Map related, isMap() should return false", jsonObject.isMap());
    }
}
