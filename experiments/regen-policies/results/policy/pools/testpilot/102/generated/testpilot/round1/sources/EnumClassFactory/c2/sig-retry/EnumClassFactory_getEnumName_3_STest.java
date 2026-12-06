package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_STest {

    @Test
    public void testGetEnumName() {
        // Create a concrete instance (EnumClassFactory is not abstract in the library;
        // if it ever becomes abstract, the anonymous subclass below will still work.)
        EnumClassFactory factory = new EnumClassFactory() {};

        // 1. $enum field present – should be returned as‑is (toString())
        //    The factory also expects a $type entry (the enum class name) to be present.
        JsonObject withEnum = new JsonObject();
        withEnum.put("$enum", "RED");          // enum constant name
        withEnum.put("$type", "Color");        // enum class name (required for the factory)
        assertEquals("RED", factory.getEnumName(withEnum));

        // 2. $type field present (and $enum missing) – should be used as fallback
        JsonObject withType = new JsonObject();
        withType.put("$type", "Size");
        assertEquals("Size", factory.getEnumName(withType));

        // 3. Neither $enum nor $type present – should return null
        JsonObject empty = new JsonObject();
        assertNull(factory.getEnumName(empty));

        // 4. $enum present but not a String – should be converted via toString()
        //    Again, $type must be supplied for the factory to recognise the object.
        JsonObject enumNonString = new JsonObject();
        enumNonString.put("$enum", 12345);
        enumNonString.put("$type", "NumberEnum");
        assertEquals("12345", factory.getEnumName(enumNonString));
    }
}
