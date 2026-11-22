package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject; // concrete subclass of JsonValue from the library
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValueTest {

    /** Helper to set protected fields via reflection */
    private void setProtectedField(Object instance, String fieldName, Object value) throws Exception {
        Field f = JsonValue.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(instance, value);
    }

    @Test
    public void testLineAndColumnAccessors() throws Exception {
        JsonObject json = new JsonObject(); // JsonObject extends JsonValue
        // set protected fields directly
        setProtectedField(json, "line", 42);
        setProtectedField(json, "col", 7);

        assertEquals(42, json.getLine());
        assertEquals(7, json.getCol());
    }

    @Test
    public void testReferenceHandling() {
        JsonObject json = new JsonObject();

        // initially not a reference
        assertFalse(json.isReference());
        assertNull(json.getReferenceId());

        // set a reference id
        json.setReferenceId(123L);
        assertTrue(json.isReference());
        assertEquals(Long.valueOf(123L), json.getReferenceId());

        // change to another id
        json.setReferenceId(0L);
        assertTrue(json.isReference());
        assertEquals(Long.valueOf(0L), json.getReferenceId());
    }

    @Test
    public void testFinishedFlag() {
        JsonObject json = new JsonObject();

        assertFalse(json.isFinished());

        json.setFinished();
        assertTrue(json.isFinished());
    }

    @Test
    public void testSetTargetUpdatesJavaType() {
        JsonObject json = new JsonObject();

        String target = "sample string";
        json.setTarget(target);

        assertSame(target, json.getTarget());
        // javaType should now be String.class
        assertEquals(String.class, json.getJavaType());
        assertEquals(String.class.getName(), json.getJavaTypeName());
    }

    @Test
    public void testSetFinishedTarget() {
        JsonObject json = new JsonObject();

        Integer target = 99;
        Object returned = json.setFinishedTarget(target, true);

        assertSame(target, returned);
        assertSame(target, json.getTarget());
        assertEquals(Integer.class, json.getJavaType());
        assertTrue(json.isFinished());
    }

    @Test
    public void testJavaTypeAndHintBehavior() {
        JsonObject json = new JsonObject();

        // Initially both are null
        assertNull(json.getJavaType());

        // Set hint only
        json.setHintType(Double.class);
        assertEquals(Double.class, json.getJavaType()); // hint used when javaType null

        // Now set javaType explicitly
        json.setJavaType(Long.class);
        assertEquals(Long.class, json.getJavaType()); // javaType overrides hint

        // Verify that hint remains unchanged
        json.setHintType(Float.class);
        assertEquals(Long.class, json.getJavaType()); // still javaType

        // javaType name
        assertEquals(Long.class.getName(), json.getJavaTypeName());
    }

    @Test
    public void testIdAndHasIdLogic() {
        JsonObject json = new JsonObject();

        // default id is -1
        assertEquals(-1L, json.getId());
        assertFalse(json.hasId());

        // set id to 0 (invalid)
        json.setId(0L);
        assertEquals(0L, json.getId());
        assertFalse(json.hasId());

        // set id to a positive value
        json.setId(5L);
        assertEquals(5L, json.getId());
        assertTrue(json.hasId());
    }

    @Test
    public void testClearResetsState() {
        JsonObject json = new JsonObject();

        json.setId(10L);
        json.setReferenceId(20L);
        json.setTarget("something");
        json.setFinished();

        // verify state before clear
        assertTrue(json.hasId());
        assertTrue(json.isReference());
        assertTrue(json.isFinished());
        assertNotNull(json.getTarget());

        // invoke clear
        json.clear();

        // after clear
        assertEquals(-1L, json.getId());
        assertNull(json.getReferenceId());
        assertNull(json.getTarget());
        // javaType and hint are cleared via clear (javaType set to null, hint stays as is per implementation)
        // According to clear(): javaType = null; refId = null; id = -1;
        // hintType is NOT cleared, so we only assert javaType is null
        assertNull(json.getJavaType()); // javaType cleared, hint may still be present but getJavaType prefers javaType
    }

    @Test
    public void testIsArrayImplementation() {
        JsonObject json = new JsonObject();
        // JsonObject represents a JSON object, not an array
        assertFalse(json.isArray());

        // For completeness, if a JsonArray were available we could test true, but we limit to library classes we know.
    }

    @Test
    public void testStaticConstantsPresence() {
        // Verify that all expected static constant strings are non‑null and have the expected values.
        assertEquals("@keys", JsonValue.KEYS);
        assertEquals("@items", JsonValue.ITEMS);
        assertEquals("@id", JsonValue.ID);
        assertEquals("@ref", JsonValue.REF);
        assertEquals("@type", JsonValue.TYPE);
        assertEquals("@t", JsonValue.SHORT_TYPE);
        assertEquals("@e", JsonValue.SHORT_ITEMS);
        assertEquals("@k", JsonValue.SHORT_KEYS);
        assertEquals("@i", JsonValue.SHORT_ID);
        assertEquals("@r", JsonValue.SHORT_REF);
        assertEquals("value", JsonValue.VALUE);
    }
}
