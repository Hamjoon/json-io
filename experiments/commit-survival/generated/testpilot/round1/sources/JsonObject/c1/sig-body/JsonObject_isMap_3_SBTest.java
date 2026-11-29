package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

public class JsonObject_isMap_3_SBTest {

    @Test
    public void testIsMap() throws Exception {
        // 1. Target is a Map – should return true regardless of the internal flag.
        JsonObject joMap = new JsonObject(new HashMap<>());
        assertTrue("JsonObject with a Map target must report isMap() == true", joMap.isMap());

        // 2. Target is not a Map and internal flag is false – should return false.
        JsonObject joPlain = new JsonObject(new Object());
        assertFalse("JsonObject with a non‑Map target and default flag must report isMap() == false", joPlain.isMap());

        // 3. Target is not a Map but internal flag is forced to true via reflection – should return true.
        JsonObject joFlag = new JsonObject(new Object());
        Field isMapField = JsonObject.class.getDeclaredField("isMap");
        isMapField.setAccessible(true);
        isMapField.setBoolean(joFlag, true);
        assertTrue("JsonObject with internal isMap flag set to true must report isMap() == true", joFlag.isMap());
    }
}
