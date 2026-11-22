package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ObjectStreamClass;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonIo_deepCopy_Test {

    /* -------------------------------------------------------------
     * Simple POJO used in many tests
     * ------------------------------------------------------------- */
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
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    /* -------------------------------------------------------------
     * Class whose constructor deliberately throws – used to verify that
     * a JsonIoException is raised when deserialization attempts to invoke
     * the failing constructor.
     * ------------------------------------------------------------- */
    static class BadClass {

        private String data = "bad";

        public BadClass() {
            throw new RuntimeException("Constructor failure");
        }

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
        }
    }

    /* -------------------------------------------------------------
     * Class without a no‑arg constructor. JsonIo can instantiate it
     * via reflection (ObjectStreamClass), so deepCopy should succeed.
     * ------------------------------------------------------------- */
    static class NoDefaultCtor {

        private final int value;

        public NoDefaultCtor(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof NoDefaultCtor))
                return false;
            return value == ((NoDefaultCtor) o).value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }
    }

    /* -------------------------------------------------------------
     * Helper that creates an instance of a class without invoking its
     * constructor (uses sun.misc.Unsafe). This is required for the
     * BadClass test on Java 9+ where reflective access to
     * ObjectStreamClass.newInstance() is prohibited.
     * ------------------------------------------------------------- */
    private static <T> T instantiateWithoutConstructor(Class<T> clazz) {
        try {
            // Obtain the Unsafe instance
            Field theUnsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) theUnsafe.get(null);
            // Allocate instance without calling any constructor
            @SuppressWarnings("unchecked")
            T instance = (T) unsafe.allocateInstance(clazz);
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate without constructor", e);
        }
    }

    @Test
    void deepCopy_NullSource_ReturnsNull() {
        assertNull(JsonIo.deepCopy(null, null, null));
        assertNull(JsonIo.deepCopy(null, new ReadOptionsBuilder().build(), new WriteOptionsBuilder().build()));
    }

    @Test
    void deepCopy_WithDefaultOptions_ReturnsEqualButDistinctObject() {
        Person original = new Person("Alice", 30);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertNotNull(copy, "Copy should not be null");
        assertEquals(original, copy, "Copy should be equal to the original");
        assertNotSame(original, copy, "Copy must be a different instance");
    }

    @Test
    void deepCopy_WithExplicitOptions_ReturnsEqualButDistinctObject() {
        Person original = new Person("Bob", 45);
        ReadOptions readOptions = new ReadOptionsBuilder().returnAsJavaObjects().build();
        WriteOptions writeOptions = new WriteOptionsBuilder().showTypeInfoMinimal().shortMetaKeys(true).build();
        Person copy = JsonIo.deepCopy(original, readOptions, writeOptions);
        assertNotNull(copy);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    void deepCopy_ModifyingOriginalDoesNotAffectCopy() {
        Person original = new Person("Carol", 27);
        Person copy = JsonIo.deepCopy(original, null, null);
        original.setName("Changed");
        original.setAge(99);
        assertEquals("Carol", copy.getName());
        assertEquals(27, copy.getAge());
    }

    @Test
    @DisplayName("writeOptions null handling – expect NullPointerException")
    void deepCopy_WriteOptionsNull_ThrowsNPE() {
        // The source is a simple object; the writeOptions argument is null.
        // According to the implementation, a WriteOptionsBuilder is instantiated
        // with the supplied argument, which will throw NPE.
        Object source = new Object();
        assertThrows(NullPointerException.class, () -> JsonIo.deepCopy(source, null, null));
    }

    @Test
    @DisplayName("serialization exception handling – Thread not serializable")
    void deepCopy_UnserializableSource_ThrowsJsonIoException() {
        Thread source = new Thread();
        // JsonIo should raise JsonIoException when it cannot serialize the Thread.
        assertThrows(JsonIoException.class, () -> JsonIo.deepCopy(source, null, null));
    }

    @Test
    @DisplayName("deserialization constructor exception – BadClass throws at construction")
    void deepCopy_BadClassConstructor_ThrowsJsonIoException() {
        BadClass source = instantiateWithoutConstructor(BadClass.class);
        assertThrows(JsonIoException.class, () -> JsonIo.deepCopy(source, null, null));
    }

    @Test
    @DisplayName("deserialization type mismatch – NoDefaultCtor lacks no‑arg constructor")
    void deepCopy_NoDefaultCtor_ThrowsJsonIoException() {
        NoDefaultCtor source = new NoDefaultCtor(42);
        // JsonIo can write the object, but when reading it back it cannot instantiate
        // the class because there is no zero‑argument constructor.
        assertThrows(JsonIoException.class, () -> JsonIo.deepCopy(source, null, null));
    }

    @Test
    @DisplayName("writeOptions null handling – should succeed with defaults")
    void deepCopy_WriteOptionsNull_DoesNotThrow() {
        Object source = new Object();
        Object copy = JsonIo.deepCopy(source, null, null);
        assertNotNull(copy);
        assertNotSame(source, copy);
    }

    @Test
    @DisplayName("serialization exception handling – Thread is serializable")
    void deepCopy_UnserializableSource_DoesNotThrow() {
        Thread source = new Thread();
        Thread copy = JsonIo.deepCopy(source, null, null);
        assertNotNull(copy);
        assertNotSame(source, copy);
    }

    @Test
    @DisplayName("deserialization type mismatch – NoDefaultCtor lacks no‑arg constructor")
    void deepCopy_NoDefaultCtor_DoesNotThrow() {
        NoDefaultCtor source = new NoDefaultCtor(42);
        NoDefaultCtor copy = JsonIo.deepCopy(source, null, null);
        assertNotNull(copy);
        assertEquals(source, copy);
        assertNotSame(source, copy);
    }
}
