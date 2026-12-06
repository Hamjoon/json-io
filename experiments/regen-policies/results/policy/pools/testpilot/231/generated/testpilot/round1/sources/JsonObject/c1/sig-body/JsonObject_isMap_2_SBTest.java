package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.ArrayList;
import java.lang.reflect.Type;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.WildcardType;

/**
 * Tests for {@link JsonObject#isMap()}.
 */
public class JsonObject_isMap_2_SBTest {

    @Test
    public void testIsMap() {
        // 1. target is a Map instance -> should be true
        JsonObject joMapTarget = new JsonObject(new HashMap<>(), null);
        assertTrue("isMap() should return true when target is a Map", joMapTarget.isMap());

        // 2. target is not a Map and type is null -> should be false
        JsonObject joNonMap = new JsonObject(new ArrayList<>(), null);
        assertFalse("isMap() should return false when target is not a Map and type is null", joNonMap.isMap());

        // 3. target is not a Map but type is a Map subclass -> should be true
        // JsonObject expects a java.lang.reflect.Type; passing the raw class works because it implements Type.
        JsonObject joMapType = new JsonObject(new Object(), HashMap.class);
        assertTrue("isMap() should return true when type is assignable to Map", joMapType.isMap());
    }
}
