package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;

public class MapResolver_traverseFields_2_SBTest {

    // -------------------------------------------------------------------------
    // Helper classes used only by this test
    // -------------------------------------------------------------------------
    static class DummyTarget {
        // fields are not used directly – they only give a Class for injector lookup
    }

    static class SomeNonRefClass {
        final String value;
        SomeNonRefClass(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            return (o instanceof SomeNonRefClass) && ((SomeNonRefClass)o).value.equals(this.value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
    }

    // -------------------------------------------------------------------------
    // Test‑specific MapResolver that overrides the public collaborators
    // -------------------------------------------------------------------------
    static class TestMapResolver extends MapResolver {
        final Map<Long, JsonObject> references = new HashMap<>();
        final List<JsonObject> pushed = new ArrayList<>();
        final ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        final Converter converter = Mockito.mock(Converter.class);
        final ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);

        TestMapResolver() {
            super(readOptions, referenceTracker, converter);
        }

        @Override
        public ReadOptions getReadOptions() { return readOptions; }

        @Override
        public Converter getConverter() { return converter; }

        @Override
        public Map<Long, JsonObject> getReferences() { return references; }

        @Override
        public void push(JsonObject obj) { pushed.add(obj); }
    }

    @Test
    public void testTraverseFields() {
        // -------------------------------------------------------------
        // Arrange – create the resolver and stub its collaborators
        // -------------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver();

        // ----- injector map for DummyTarget -----
        Injector intInjector = Mockito.mock(Injector.class);
        Mockito.when(intInjector.getType()).thenReturn((Class) Integer.class);
        Injector emptyStringInjector = Mockito.mock(Injector.class);
        Mockito.when(emptyStringInjector.getType()).thenReturn((Class) Integer.class);
        Injector nonRefInjector = Mockito.mock(Injector.class);
        Mockito.when(nonRefInjector.getType()).thenReturn((Class) SomeNonRefClass.class);
        Injector nestedInjector = Mockito.mock(Injector.class);
        Mockito.when(nestedInjector.getType()).thenReturn((Class) String.class); // not used, just present

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", intInjector);
        injectorMap.put("emptyStringField", emptyStringInjector);
        injectorMap.put("nonRefField", nonRefInjector);
        injectorMap.put("nestedField", nestedInjector);

        Mockito.when(resolver.getReadOptions().getDeepInjectorMap(DummyTarget.class))
               .thenReturn(injectorMap);
        Mockito.when(resolver.getReadOptions().isNonReferenceableClass(SomeNonRefClass.class))
               .thenReturn(true);

        // ----- converter behaviour -----
        Mockito.when(resolver.getConverter().convert("42", Integer.class)).thenReturn(42);
        Mockito.when(resolver.getConverter().convert("", Integer.class)).thenReturn(null);
        Mockito.when(resolver.getConverter().convert("test", SomeNonRefClass.class))
               .thenReturn(new SomeNonRefClass("test"));

        // -------------------------------------------------------------
        // Build the JsonObject that will be traversed
        // -------------------------------------------------------------
        JsonObject root = new JsonObject();
        root.setTarget(new DummyTarget());

        // 1. null value
        root.put("nullField", null);

        // 2. array value
        String[] array = new String[]{"a", "b"};
        root.put("arrayField", array);

        // 3. primitive conversion via injector
        root.put("intField", "42");

        // 4. empty string that should become null via injector
        root.put("emptyStringField", "");

        // 5. non‑referenceable class – JsonObject with a raw value
        JsonObject nonRefObj = new JsonObject();
        nonRefObj.setValue("test");
        root.put("nonRefField", nonRefObj);

        // 6. reference handling – JsonObject that only contains a reference id
        JsonObject refHolder = new JsonObject();
        refHolder.setReferenceId(1L);
        root.put("refField", refHolder);
        JsonObject actualRef = new JsonObject();
        actualRef.put("someKey", "someValue");
        resolver.getReferences().put(1L, actualRef);

        // 7. nested JsonObject without a reference id (should be pushed)
        JsonObject nested = new JsonObject();
        nested.put("inner", "value");
        root.put("nestedField", nested);

        // -------------------------------------------------------------
        // Act – invoke the method under test
        // -------------------------------------------------------------
        resolver.traverseFields(root);

        // -------------------------------------------------------------
        // Assert – verify the map has been transformed as expected
        // -------------------------------------------------------------
        // null stays null
        assertTrue(root.containsKey("nullField"));
        assertNull(root.get("nullField"));

        // array stays the same object (but a JsonObject representing the array was pushed)
        assertSame(array, root.get("arrayField"));
        JsonObject pushedArray = resolver.pushed.stream()
                .filter(j -> j.getJsonArray() != null)
                .findFirst()
                .orElse(null);
        assertNotNull(pushedArray);
        assertArrayEquals(array, pushedArray.getJsonArray());

        // primitive conversion
        assertEquals(42, root.get("intField"));

        // empty string converted to null
        assertNull(root.get("emptyStringField"));

        // non‑referenceable class – the JsonObject's value should be converted
        JsonObject afterNonRef = (JsonObject) root.get("nonRefField");
        assertEquals(new SomeNonRefClass("test"), afterNonRef.getValue());

        // reference field should now point to the actual referenced JsonObject
        JsonObject afterRef = (JsonObject) root.get("refField");
        assertSame(actualRef, afterRef);

        // nested JsonObject should have been pushed (but left unchanged in the map)
        JsonObject afterNested = (JsonObject) root.get("nestedField");
        assertEquals("value", afterNested.get("inner"));
        assertTrue(resolver.pushed.contains(afterNested));

        // target should be cleared
        assertNull(root.getTarget());
    }
}
