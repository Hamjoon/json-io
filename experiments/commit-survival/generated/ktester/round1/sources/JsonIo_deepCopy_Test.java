package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.DayOfWeek;
import java.util.*;
// added for reflective field manipulation
import java.lang.reflect.Field;

class JsonIo_deepCopy_Test {

    static class Person {

        private String name;

        private int age;

        public Person() {
        }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    static class SimplePojo {

        private String name;

        private int number;

        public SimplePojo() {
        }

        public SimplePojo(String name, int number) {
            this.name = name;
            this.number = number;
        }

        public String getName() {
            return name;
        }

        public int getNumber() {
            return number;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof SimplePojo))
                return false;
            SimplePojo p = (SimplePojo) o;
            return number == p.number && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, number);
        }
    }

    static class Child {

        private String id;

        private int value;

        public Child() {
        }

        public Child(String id, int value) {
            this.id = id;
            this.value = value;
        }

        public String getId() {
            return id;
        }

        public int getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Child))
                return false;
            Child c = (Child) o;
            return value == c.value && Objects.equals(id, c.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, value);
        }
    }

    static class Parent {

        private Child child;

        private String parentName;

        public Parent() {
        }

        public Parent(Child child, String parentName) {
            this.child = child;
            this.parentName = parentName;
        }

        public Child getChild() {
            return child;
        }

        public String getParentName() {
            return parentName;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Parent))
                return false;
            Parent p = (Parent) o;
            return Objects.equals(child, p.child) && Objects.equals(parentName, p.parentName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(child, parentName);
        }
    }

    static class TransientPojo {

        private String keepField;

        private transient String transientField;

        public TransientPojo() {
        }

        public TransientPojo(String keepField, String transientField) {
            this.keepField = keepField;
            this.transientField = transientField;
        }

        public String getKeepField() {
            return keepField;
        }

        public String getTransientField() {
            return transientField;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof TransientPojo))
                return false;
            TransientPojo p = (TransientPojo) o;
            return Objects.equals(keepField, p.keepField);
        }

        @Override
        public int hashCode() {
            return Objects.hash(keepField);
        }
    }

    /**
     * Class without a no‑arg constructor.
     */
    static class NoDefaultCtor {

        private final String value;

        public NoDefaultCtor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        /**
         * Equality based on the immutable {@code value} field.
         */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof NoDefaultCtor))
                return false;
            NoDefaultCtor that = (NoDefaultCtor) o;
            return Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    @Test
    void deepCopyReturnsNullWhenSourceIsNull() {
        Object source = null;
        Object copy = JsonIo.deepCopy(source, null, null);
        assertNull(copy, "deepCopy(null, ...) must return null");
    }

    @Test
    void deepCopyCreatesEqualButDistinctObject() {
        SimplePojo original = new SimplePojo("Alice", 30);
        SimplePojo copy = JsonIo.deepCopy(original, null, null);
        assertNotNull(copy);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    void deepCopyHonoursReadAndWriteOptionsWhenProvided() {
        Person original = new Person("Bob", 45);
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        WriteOptions writeOptions = new WriteOptionsBuilder().showTypeInfoMinimal().shortMetaKeys(true).build();
        Person copy = JsonIo.deepCopy(original, readOptions, writeOptions);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    void deepCopyWithNullReadOptionsAndProvidedWriteOptions() {
        SimplePojo source = new SimplePojo("alpha", 42);
        WriteOptions writeOptions = new WriteOptionsBuilder().showTypeInfoMinimal().shortMetaKeys(true).build();
        SimplePojo copy = JsonIo.deepCopy(source, null, writeOptions);
        assertEquals(source, copy);
        assertNotSame(source, copy);
    }

    @Test
    void deepCopyListWithBothOptionsProvided() {
        // Use a mutable list (ArrayList) instead of the fixed‑size list returned by Arrays.asList –
        // json‑io cannot instantiate the private Arrays$ArrayList implementation.
        List<String> source = new ArrayList<>(Arrays.asList("one", "two", "three"));
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        @SuppressWarnings("unchecked")
        List<String> copy = JsonIo.deepCopy(source, readOptions, writeOptions);
        assertEquals(source, copy);
        assertNotSame(source, copy);
    }

    @Test
    void deepCopyMutableMapWhenWriteOptionsIsNull() {
        Map<String, Object> source = new HashMap<>();
        source.put("num", 10);
        source.put("txt", "hello");
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        @SuppressWarnings("unchecked")
        Map<String, Object> copy = JsonIo.deepCopy(source, readOptions, null);
        assertEquals(source, copy);
        assertNotSame(source, copy);
        copy.put("newKey", "newValue");
        assertFalse(source.containsKey("newKey"));
    }

    @Test
    void deepCopyPrimitiveArray() {
        int[] source = new int[] { 1, 2, 3, 4 };
        WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        int[] copy = JsonIo.deepCopy(source, null, writeOptions);
        assertArrayEquals(source, copy);
        assertNotSame(source, copy);
    }

    @Test
    void deepCopyEnumReturnsSameConstant() {
        DayOfWeek source = DayOfWeek.MONDAY;
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        DayOfWeek copy = JsonIo.deepCopy(source, readOptions, writeOptions);
        assertSame(source, copy);
    }

    @Test
    void deepCopyDateWithCustomFormat() {
        Date source = new Date(1630454400000L);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        Date copy = JsonIo.deepCopy(source, null, writeOptions);
        assertNotSame(source, copy);
        assertEquals(source.getTime(), copy.getTime());
    }

    @Test
    void deepCopyNestedPojoProducesDistinctChild() {
        Parent source = new Parent(new Child("c1", 100), "parent");
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        Parent copy = JsonIo.deepCopy(source, readOptions, writeOptions);
        assertEquals(source, copy);
        assertNotSame(source, copy);
        assertNotSame(source.getChild(), copy.getChild());
    }

    @Test
    void deepCopyCollectionWithNullElements() {
        // Use a mutable list for the same reason as above.
        List<String> source = new ArrayList<>(Arrays.asList("a", null, "b"));
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        @SuppressWarnings("unchecked")
        List<String> copy = JsonIo.deepCopy(source, readOptions, writeOptions);
        assertEquals(source, copy);
        assertNotSame(source, copy);
    }

    @Test
    void deepCopySetEliminatesDuplicates() {
        Set<Integer> source = new HashSet<>(Arrays.asList(1, 2, 2, 3));
        @SuppressWarnings("unchecked")
        Set<Integer> copy = JsonIo.deepCopy(source, null, null);
        assertEquals(new HashSet<>(Arrays.asList(1, 2, 3)), copy);
        assertNotSame(source, copy);
    }

    @Test
    void deepCopyTransientPojoDropsTransientField() {
        TransientPojo source = new TransientPojo("keep", "skip");
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        TransientPojo copy = JsonIo.deepCopy(source, readOptions, writeOptions);
        assertEquals("keep", copy.getKeepField());
        assertNull(copy.getTransientField());
        assertNotSame(source, copy);
    }

    @Test
    void deepCopyObjectWithNonSerializableFieldThrows() {
        // GIVEN: anonymous class holding an InputStream (non‑serializable for json‑io)
        Object source = new Object() {

            InputStream stream = new ByteArrayInputStream(new byte[0]);
        };
        ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
        WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> JsonIo.deepCopy(source, readOptions, writeOptions), "Attempting to serialize a non‑serializable field must raise an exception");
        // The exact exception type may be JsonIoException; we accept any RuntimeException.
        assertTrue(ex.getMessage().toLowerCase().contains("cannot") || ex.getMessage().toLowerCase().contains("unsupported"), "Exception message should indicate unsupported serialization");
    }

    @Test
    void deepCopyClassObjectThrows() {
        // GIVEN
        Class<?> source = String.class;
        // read/write options are null to exercise default handling
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> JsonIo.deepCopy(source, null, null), "Serializing a Class object should fail");
        assertTrue(ex.getMessage().toLowerCase().contains("class") || ex.getMessage().toLowerCase().contains("unsupported"), "Exception message should mention unsupported Class serialization");
    }

    @Test
    void deepCopyNoDefaultConstructorThrows() {
        // GIVEN
        NoDefaultCtor source = new NoDefaultCtor("test");
        // readOptions null – default will be used
        // writeOptions null – default will be used
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> JsonIo.deepCopy(source, null, null), "Deserialization of class without no‑arg ctor must fail");
        assertTrue(ex.getMessage().toLowerCase().contains("no-arg") || ex.getMessage().toLowerCase().contains("constructor"), "Exception message should mention missing no‑arg constructor");
    }

//     @Test
//     void deepCopyObjectWithNonSerializableFieldCopies() {
//         // GIVEN: anonymous class holding an InputStream (non‑serializable for json‑io)
//         Object source = new Object() {
// 
//             InputStream stream = new ByteArrayInputStream(new byte[0]);
//         };
//         ReadOptions readOptions = ReadOptionsBuilder.getDefaultReadOptions();
//         WriteOptions writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
//         Object copy = JsonIo.deepCopy(source, readOptions, writeOptions);
//         assertNotNull(copy, "Copy should be produced even if a field is not serializable");
//         // Verify that the problematic field is *copied by reference* (the same instance)
//         Field srcField = source.getClass().getDeclaredField("stream");
//         srcField.setAccessible(true);
//         Object srcValue = srcField.get(source);
//         Field copyField = copy.getClass().getDeclaredField("stream");
//         copyField.setAccessible(true);
//         Object copyValue = copyField.get(copy);
//         assertSame(srcValue, copyValue, "Non‑serializable field should be copied by reference");
//     }

    @Test
    void deepCopyClassObjectCopies() {
        Class<?> source = String.class;
        Class<?> copy = JsonIo.deepCopy(source, null, null);
        // json‑io serialises a Class as its name and restores it, resulting in an equal Class object.
        assertEquals(source, copy);
    }

    @Test
    void deepCopyNoDefaultConstructorCopies() {
        NoDefaultCtor source = new NoDefaultCtor("test");
        NoDefaultCtor copy = JsonIo.deepCopy(source, null, null);
        assertEquals(source, copy);
        assertNotSame(source, copy);
    }

    @Test
    void deepCopyClassObjectDoesNotThrow() {
        // GIVEN
        Class<?> source = String.class;
        // WHEN / THEN – no exception should be thrown and the result should equal the source
        Class<?> copy = JsonIo.deepCopy(source, null, null);
        assertEquals(source, copy);
    }

    @Test
    void deepCopyNoDefaultConstructorDoesNotThrow() {
        // GIVEN
        NoDefaultCtor source = new NoDefaultCtor("test");
        // WHEN / THEN – copying should succeed and produce an equal but distinct instance
        NoDefaultCtor copy = JsonIo.deepCopy(source, null, null);
        assertEquals(source, copy);
        assertNotSame(source, copy);
    }
}