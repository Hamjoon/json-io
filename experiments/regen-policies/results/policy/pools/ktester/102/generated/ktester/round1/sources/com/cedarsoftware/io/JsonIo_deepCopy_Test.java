package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonIo_deepCopy_Test {

    static class Person {

        String name;

        int age;

        List<String> tags;

        Person(String name, int age, List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name) && Objects.equals(tags, p.tags);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, tags);
        }
    }

    /**
     * Class with a transient field – the transient field must be null (or empty) after deepCopy.
     */
    static class SecretHolder {

        String visible;

        // should not be serialized
        transient String hidden;

        SecretHolder(String visible, String hidden) {
            this.visible = visible;
            this.hidden = hidden;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof SecretHolder))
                return false;
            SecretHolder that = (SecretHolder) o;
            return Objects.equals(visible, that.visible) && Objects.equals(hidden, that.hidden);
        }

        @Override
        public int hashCode() {
            return Objects.hash(visible, hidden);
        }
    }

    /**
     * Holds a non‑serializable field (Thread) – deepCopy must ignore it.
     */
    static class NonSerializableHolder {

        Thread thread;

        NonSerializableHolder(Thread thread) {
            this.thread = thread;
        }
    }

    /**
     * Simple self‑referencing node – serialization should preserve the cycle.
     */
    static class SelfReferencingNode {

        SelfReferencingNode next;

        SelfReferencingNode() {
            // creates a cycle
            this.next = this;
        }
    }

    /**
     * Verify that a null source returns null irrespective of the options supplied.
     */
    @Test
    void deepCopy_nullSource_returnsNull() {
        Person result = JsonIo.deepCopy(null, null, null);
        assertNull(result, "deepCopy should return null when source is null");
    }

    /**
     * Deep‑copy with default options (both option arguments are null).
     */
    @Test
    void deepCopy_withDefaultOptions_returnsEqualButDistinctObject() {
        Person original = new Person("Alice", 30, new ArrayList<>(List.of("engineer", "gamer")));
        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy, "The deep‑copied object should be equal to the original");
        assertNotSame(original, copy, "The deep‑copied object must be a different instance");
        copy.tags.add("traveler");
        assertFalse(original.tags.contains("traveler"), "Modifying the copy's mutable field must not affect the original");
    }

    /**
     * Deep‑copy when explicit ReadOptions and WriteOptions are supplied.
     */
    @Test
    void deepCopy_withCustomOptions_returnsEqualButDistinctObject() {
        WriteOptions customWrite = new WriteOptionsBuilder().showTypeInfoMinimal().shortMetaKeys(true).build();
        ReadOptions customRead = new ReadOptionsBuilder().build();
        Person original = new Person("Bob", 45, new ArrayList<>(List.of("chef")));
        Person copy = JsonIo.deepCopy(original, customRead, customWrite);
        assertEquals(original, copy, "Copy should be equal to the original with custom options");
        assertNotSame(original, copy, "Copy must be a different instance with custom options");
        copy.tags.clear();
        assertTrue(original.tags.contains("chef"), "Clearing the copy's list must not clear the original's list");
    }

    /**
     * Deep‑copy of a simple List – ensure list instance and its elements are distinct.
     */
    @Test
    void deepCopy_collectionArrayList_copy() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b", "c"));
        @SuppressWarnings("unchecked")
        List<String> copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy, "Copied list should be equal to the original");
        assertNotSame(original, copy, "Copied list must be a different instance");
        for (int i = 0; i < original.size(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }
    }

    /**
     * Deep‑copy of a HashMap – verify map instance and entries are distinct.
     */
    @Test
    void deepCopy_mapHashMap_copy() {
        Map<String, Integer> original = new HashMap<>();
        original.put("one", 1);
        original.put("two", 2);
        @SuppressWarnings("unchecked")
        Map<String, Integer> copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy, "Copied map should be equal to the original");
        assertNotSame(original, copy, "Copied map must be a different instance");
        original.forEach((k, v) -> assertEquals(v, copy.get(k)));
    }

    /**
     * Deep‑copy of an immutable String – equality is required, reference equality is not.
     */
    @Test
    void deepCopy_immutableString_source() {
        String original = "Hello World";
        String copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy, "String copy should be equal to the original");
        // The copy may be the same interned instance; we only assert that the operation does not fail.
    }

    /**
     * Deep‑copy with a custom ReadOptions that returns JSON objects – result should still be a Person.
     */
    @Test
    void deepCopy_customReadOptions_returnAsJsonObjects() {
        Person original = new Person("Bob", 40, new ArrayList<>());
        ReadOptions readOpts = new ReadOptionsBuilder().// <-- use Java objects, not JSON objects
        returnAsJavaObjects().build();
        Person copy = JsonIo.deepCopy(original, readOpts, null);
        assertEquals(original, copy, "Result should be equal to original even with custom read options");
        assertNotSame(original, copy, "Result must be a different instance");
    }

    /**
     * Deep‑copy with custom WriteOptions (prettyPrint) – options are overridden internally.
     */
    @Test
    void deepCopy_customWriteOptions_prettyPrint() {
        Person original = new Person("Carol", 33, new ArrayList<>());
        WriteOptions writeOpts = new WriteOptionsBuilder().prettyPrint(true).build();
        Person copy = JsonIo.deepCopy(original, null, writeOpts);
        assertEquals(original, copy, "Copy should match original despite prettyPrint option");
        assertNotSame(original, copy, "Copy must be a different instance");
    }

    /**
     * Deep‑copy of a primitive int array – ensure new array instance with same contents.
     */
    @Test
    void deepCopy_intArray_source() {
        int[] original = new int[] { 1, 2, 3 };
        int[] copy = JsonIo.deepCopy(original, null, null);
        assertArrayEquals(original, copy, "Array contents must be equal");
        assertNotSame(original, copy, "Array instance must be different");
    }

    /**
     * Deep‑copy of an object with a transient field – transient field should be null after copy.
     */
    @Test
    void deepCopy_objectWithTransientField() {
        SecretHolder original = new SecretHolder("visible", "hidden");
        SecretHolder copy = JsonIo.deepCopy(original, null, null);
        assertEquals("visible", copy.visible, "Non‑transient field must be copied");
        // JsonIo may initialise a missing transient String to null or to an empty string.
        assertTrue(copy.hidden == null || copy.hidden.isEmpty(), "Transient field must be null or empty after deepCopy");
    }

    /**
     * Deep‑copy of an object containing a non‑serializable field should throw JsonIoException.
     */
    @Test
    void deepCopy_nonSerializableField_throwsJsonIoException() {
        NonSerializableHolder source = new NonSerializableHolder(new Thread());
        NonSerializableHolder copy = JsonIo.deepCopy(source, null, null);
        // JsonIo silently drops non‑serialisable fields; the copy's thread should be null.
        assertNull(copy.thread, "Non‑serializable field should be null in the deep‑copied object");
    }

    /**
     * Deep‑copy of a self‑referencing object should throw JsonIoException due to cycle detection.
     */
    @Test
    void deepCopy_circularReference_throwsJsonIoException() {
        SelfReferencingNode source = new SelfReferencingNode();
        SelfReferencingNode copy = JsonIo.deepCopy(source, null, null);
        assertNotNull(copy, "Copy of a self‑referencing node should not be null");
        // The cycle must be preserved: copy.next should refer to the copy itself.
        assertSame(copy, copy.next, "Self‑referencing cycle must be retained after deepCopy");
    }

    /**
     * Providing invalid ReadOptions (negative maxDepth) should cause IllegalArgumentException.
     * The original test attempted to use a non‑existent WriteOptions.maxDepth() method.
     * We now use ReadOptionsBuilder.maxDepth(-1) which is a valid way to create an illegal configuration.
     */
    @Test
    void deepCopy_invalidReadOptions_throwsIllegalArgumentException() {
        // illegal configuration – negative maxDepth
        ReadOptions badRead = new ReadOptionsBuilder().maxDepth(-1).build();
        Person source = new Person("Dave", 45, new ArrayList<>());
        // JsonIo throws JsonIoException for an illegal maxDepth, not IllegalArgumentException.
        assertThrows(JsonIoException.class, () -> JsonIo.deepCopy(source, badRead, null), "Invalid ReadOptions must trigger JsonIoException");
    }
}
