package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class ObjectResolver_assignField_2_SDTest {

    /**
     * Simple {@link Injector} implementation that records the parameters passed to {@code setField}.
     */
    private static class RecordingInjector implements Injector {
        Object targetObject;
        String fieldName;
        Object value;

        RecordingInjector(Object targetObject) {
            this.targetObject = targetObject;
        }

        @Override
        public void setField(Object target, String fieldName, Object value) {
            this.targetObject = target;
            this.fieldName = fieldName;
            this.value = value;
        }

        // The remaining methods of the Injector interface are not needed for this test.
        @Override public Object getField(Object target, String fieldName) { return null; }
        @Override public void setStaticField(Class<?> clazz, String fieldName, Object value) {}
        @Override public Object getStaticField(Class<?> clazz, String fieldName) { return null; }
        @Override public void setConstructorArgument(Object target, int index, Object value) {}
        @Override public Object getConstructorArgument(Object target, int index) { return null; }
        @Override public void setArrayElement(Object array, int index, Object value) {}
        @Override public Object getArrayElement(Object array, int index) { return null; }
        @Override public void setCollectionElement(Object collection, Object value) {}
        @Override public void setMapEntry(Object map, Object key, Object value) {}
        @Override public void setEnumConstant(Object enumObj, String name) {}
        @Override public void setProxy(Object proxy, Object handler) {}
        @Override public void setObject(Object target, Object value) {}
        @Override public Object getObject(Object target) { return null; }
    }

    @Test
    public void testAssignField() {
        // Arrange ------------------------------------------------------------
        // Dummy target object whose field will be set.
        DummyTarget dummyTarget = new DummyTarget();

        // Our RecordingInjector will capture the call made by assignField.
        RecordingInjector injector = new RecordingInjector(dummyTarget);

        // Build a JsonObject that mimics the structure expected by assignField.
        // The JSON-IO library uses the key "fieldName" to indicate which Java field
        // should receive the value.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("fieldName", "myField");

        // The value that should be assigned to the field.
        String rhs = "assignedValue";

        // Act ----------------------------------------------------------------
        new ObjectResolver().assignField(jsonObj, injector, rhs);

        // Assert -------------------------------------------------------------
        // Verify that the injector recorded the correct target, field name and value.
        assertSame("Injector should receive the original target object",
                dummyTarget, injector.targetObject);
        assertEquals("Field name extracted from JsonObject should be used",
                "myField", injector.fieldName);
        assertEquals("Value passed as rhs should be assigned to the field",
                rhs, injector.value);
    }

    /**
     * Simple POJO used only as a placeholder target for the injector.
     */
    public static class DummyTarget {
        // No fields are required; the test only checks that the same instance is passed.
    }
}
