package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.stream.Stream;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_createJavaFromJson_Test {

    // -----------------------------------------------------------------------
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * Concrete resolver used for the tests.
     */
    private TestResolver resolver;

    /**
     * Simple object that {@code createInstance} will return for the JsonObject branch.
     */
    private static final String INSTANCE_RETURNED = "instance-from-createInstance";

    /**
     * Simple subclass of {@link JsonObject} used to verify that the
     * {@code else‑if (root instanceof JsonObject)} branch also matches subclasses.
     */
    private static class MyJsonObject extends JsonObject {
        // No additional behaviour required for the test.
    }

    /**
     * Minimal concrete subclass of {@link Resolver} that supplies no‑op
     * implementations for abstract members.  It also overrides {@code createInstance}
     * so that the test can control the value that is returned for the JsonObject
     * branch.
     */
    private static class TestResolver extends Resolver {

        /**
         * Value that {@link #createInstance(JsonObject)} will return.
         */
        private Object instanceToReturn;

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        void setInstanceToReturn(Object instance) {
            this.instanceToReturn = instance;
        }

        /**
         * Expose the protected stack size for assertions.
         */
        int stackSize() {
            return super.stack.size();
        }

        /**
         * Peek at the top of the internal stack (used only by tests).
         */
        JsonObject peekStack() {
            return super.stack.peek();
        }

        /**
         * Clear the stack – useful for parameterised tests.
         */
        void clearStack() {
            super.stack.clear();
        }

        // -------------------------------------------------------------------
        // Overridden abstract / hook methods – all are no‑ops for the purpose
        // of these unit tests.
        // -------------------------------------------------------------------
        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // no‑op
        }

        @Override
        protected void cleanup() {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        // -------------------------------------------------------------------
        // Hook for the test – replace the default instance creation logic.
        // -------------------------------------------------------------------
        @Override
        Object createInstance(JsonObject jsonObj) {
            // Return the pre‑configured stub instance.
            return instanceToReturn;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh resolver for every test.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.setInstanceToReturn(INSTANCE_RETURNED);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock interactions so that each test starts clean.
        clearInvocations(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * Supplies various {@code Object[]} instances:
     * <ul>
     *   <li>non‑empty array</li>
     *   <li>empty array</li>
     *   <li>multi‑dimensional array</li>
     * </ul>
     */
    private static Stream<Object[]> objectArrayProvider() {
        return Stream.of(new Object[] { "one", "two" }, new Object[0], new String[][] { { "a", "b" }, { "c" } });
    }

    /**
     * Retrieves the value of a (potentially private) field from an object via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value, or {@code null} if the field cannot be accessed
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            fail("Unable to access field '" + fieldName + "' on " + target.getClass(), e);
            // unreachable
            return null;
        }
    }

    @Test
    void createJavaFromJson_whenRootIsArray_returnsSameArrayAndPushesWrapper() {
        // GIVEN
        Object[] source = new Object[] { "one", 2, true };
        // WHEN
        Object result = resolver.createJavaFromJson(source);
        // THEN
        assertSame(source, result, "The original array must be returned unchanged.");
        // The resolver should have pushed exactly one JsonObject onto its stack.
        assertEquals(1, resolver.stackSize(), "A JsonObject wrapper should have been pushed onto the internal stack.");
        // The wrapper should hold the original array as its target.
        JsonObject wrapper = resolver.peekStack();
        assertNotNull(wrapper, "The wrapper object must not be null.");
    }

    @Test
    void createJavaFromJson_whenRootIsJsonObject_returnsCreatedInstanceAndPushesIt() {
        // GIVEN
        JsonObject jsonObj = new JsonObject();
        // WHEN
        Object result = resolver.createJavaFromJson(jsonObj);
        // THEN
        assertSame(INSTANCE_RETURNED, result, "The object returned by the overridden createInstance method must be propagated.");
        assertEquals(1, resolver.stackSize(), "The JsonObject should have been pushed onto the internal stack.");
        assertSame(jsonObj, resolver.peekStack(), "The JsonObject that was supplied must be the one stored on the stack.");
    }

    @Test
    void createJavaFromJson_whenRootIsOtherType_returnsArgumentUnmodified() {
        // GIVEN
        String payload = "just a plain string";
        // WHEN
        Object result = resolver.createJavaFromJson(payload);
        // THEN
        assertSame(payload, result, "For non‑array / non‑JsonObject inputs the argument must be returned unchanged.");
        assertEquals(0, resolver.stackSize(), "No element should have been pushed onto the stack for this branch.");
    }

    @Test
    void createJavaFromJson_whenRootIsNull_returnsNullAndLeavesStackUntouched() {
        Object result = resolver.createJavaFromJson(null);
        assertNull(result, "Null input must be returned as null.");
        assertEquals(0, resolver.stackSize(), "Stack must remain empty when root is null.");
    }

    /**
     * Parameterised test that validates the behaviour for every kind of
     * {@code Object[]} root (including empty and multi‑dimensional arrays).
     */
    @ParameterizedTest
    @MethodSource("objectArrayProvider")
    void createJavaFromJson_whenRootIsObjectArray_variants(Object[] root) {
        Object result = resolver.createJavaFromJson(root);
        assertSame(root, result, "The same Object[] instance must be returned.");
        assertEquals(1, resolver.stackSize(), "A JsonObject wrapper should be pushed for any Object[] root.");
        JsonObject wrapper = resolver.peekStack();
        assertNotNull(wrapper, "Wrapper must not be null.");
        // Verify that the wrapper correctly references the original array.
        assertSame(root, getField(wrapper, "target"), "Wrapper.target must reference the original array.");
        assertSame(root, getField(wrapper, "jsonArray"), "Wrapper.jsonArray must reference the original array.");
        // Clean up for the next iteration.
        resolver.clearStack();
    }

    @Test
    void createJavaFromJson_whenRootIsPrimitiveArray_returnsArrayWithoutPush() {
        int[] primitiveArray = new int[] { 1, 2, 3 };
        Object result = resolver.createJavaFromJson(primitiveArray);
        assertSame(primitiveArray, result, "Primitive arrays must be returned unchanged.");
        assertEquals(0, resolver.stackSize(), "Resolver must not push for primitive arrays.");
    }

    @Test
    void createJavaFromJson_whenRootIsSubclassOfJsonObject_behavesLikeJsonObject() {
        MyJsonObject myJson = new MyJsonObject();
        Object result = resolver.createJavaFromJson(myJson);
        assertSame(INSTANCE_RETURNED, result, "createInstance should be invoked for subclasses of JsonObject.");
        assertEquals(1, resolver.stackSize(), "The subclass instance must be pushed onto the stack.");
        assertSame(myJson, resolver.peekStack(), "The exact subclass instance must be stored on the stack.");
    }

    @Test
    void createJavaFromJson_whenRootIsArbitraryObject_returnsSameObjectNoPush() {
        Date now = new Date();
        Object result = resolver.createJavaFromJson(now);
        assertSame(now, result, "Non‑array, non‑JsonObject objects must be returned unchanged.");
        assertEquals(0, resolver.stackSize(), "Stack must stay untouched for ordinary objects.");
    }
}
