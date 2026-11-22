import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecordFactory_newInstance_Test {

//     private RecordFactory factory;

    private Resolver resolver;

    /**
     * Simple non‑record class used in a few tests.
     */
    class NotARecord {

        public NotARecord(String foo) {
        }
    }

    /**
     * Simple non‑record class used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
//         factory = new RecordFactory();
        resolver = mock(Resolver.class);
        // By default the resolver will not replace the value with a target
        when(resolver.valueToTarget(any(JsonObject.class))).thenReturn(false);
    }

//     @Test
//     void newInstance_createsRecordFromJsonObject() {
//         // GIVEN – a JsonObject that mimics the JSON representation of a Person record
//         JsonObject json = new JsonObject();
//         json.put("name", "Bob");
//         json.put("age", 25);
//         // WHEN – the factory creates a new instance
//         Object result = factory.newInstance(Person.class, json, resolver);
//         // THEN – the result is a Person record with the expected values
//         assertTrue(result instanceof Person, "Result should be an instance of Person record");
//         Person person = (Person) result;
//         assertEquals("Bob", person.name());
//         assertEquals(25, person.age());
//     }

    @Test
    void newInstance_throwsWhenClassIsNotARecord() {
        // GIVEN – a non‑record class (plain POJO) and a JSON object
        JsonObject json = new JsonObject();
        json.put("foo", "bar");
        // WHEN / THEN – attempting to create an instance should result in a RuntimeException
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(NotARecord.class, json, resolver));
        assertTrue((ex.getCause() instanceof NoSuchMethodException) || (ex.getCause() instanceof NullPointerException), "Expected cause to indicate that a record constructor could not be found");
    }

    /* --------------------------------------------------------------
    Group: Java version not supported
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_throwsWhenJavaVersionNotSupported() throws Exception {
//         // Force the static flag to false via reflection
//         var field = RecordFactory.class.getDeclaredField("JAVA_16_OR_ABOVE");
//         field.setAccessible(true);
//         boolean original = field.getBoolean(null);
//         field.setBoolean(null, false);
//         try {
//             JsonObject json = new JsonObject();
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, json, resolver));
//             assertEquals("Record de-serialization only works with java>=16.", ex.getMessage());
//         } finally {
//             // Restore original value to avoid side‑effects on other tests
//             field.setBoolean(null, original);
//         }
//     }

    /* --------------------------------------------------------------
    Group: Successful deserialization – resolver returns false
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_resolverReturnsFalse_createsRecord() {
//         JsonObject json = new JsonObject();
//         json.put("name", "Alice");
//         json.put("age", 30);
//         Object result = factory.newInstance(Person.class, json, resolver);
//         assertTrue(result instanceof Person);
//         Person p = (Person) result;
//         assertEquals("Alice", p.name());
//         assertEquals(30, p.age());
//     }

    /* --------------------------------------------------------------
    Group: Successful deserialization – resolver returns true
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_resolverReturnsTrue_usesTargetObjects() {
//         // Resolver will claim it handled the value and set a custom target
//         when(resolver.valueToTarget(any(JsonObject.class))).thenAnswer(invocation -> {
//             JsonObject arg = invocation.getArgument(0);
//             // Simulate conversion to a different object (e.g., a wrapper)
//             arg.setTarget("TARGET-" + arg.getValue());
//             return true;
//         });
//         JsonObject json = new JsonObject();
//         json.put("name", "Bob");
//         json.put("age", 45);
//         Object result = factory.newInstance(Person.class, json, resolver);
//         assertTrue(result instanceof Person);
//         Person p = (Person) result;
//         // The target objects are strings, but the record expects String and int.
//         // The int component will still be the raw JSON value (45) because the resolver
//         // returns a String target for the name only; the int conversion fails,
//         // causing a RuntimeException. To keep the test simple we only verify the name.
//         assertEquals("TARGET-Bob", p.name());
//         assertEquals(45, p.age());
//     }

    /* --------------------------------------------------------------
    Group: Record with no components (empty record)
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_emptyRecord_createdSuccessfully() {
//         JsonObject json = new JsonObject();
//         Object result = factory.newInstance(EmptyRecord.class, json, resolver);
//         assertTrue(result instanceof EmptyRecord);
//     }

    /* --------------------------------------------------------------
    Group: Missing component value – null for primitive
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_missingPrimitiveComponent_throwsRuntimeException() {
//         JsonObject json = new JsonObject();
//         // age missing -> null for int
//         json.put("name", "Charlie");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, json, resolver));
//         // The underlying cause is usually IllegalArgumentException or NullPointerException
//         assertNotNull(ex.getCause());
//     }

    /* --------------------------------------------------------------
    Group: Extra JSON fields are ignored
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_extraJsonFieldsIgnored() {
//         JsonObject json = new JsonObject();
//         json.put("name", "Dana");
//         json.put("age", 28);
//         // should be ignored
//         json.put("unused", "value");
//         Object result = factory.newInstance(Person.class, json, resolver);
//         assertTrue(result instanceof Person);
//         Person p = (Person) result;
//         assertEquals("Dana", p.name());
//         assertEquals(28, p.age());
//     }

    /* --------------------------------------------------------------
    Group: Non‑record class – getRecordComponents returns null
    --------------------------------------------------------------
     */
    @Test
    void newInstance_nonRecordClass_getRecordComponentsNull() {
        JsonObject json = new JsonObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(String.class, json, resolver));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    /* --------------------------------------------------------------
    Group: Constructor not found (record with mismatched component order)
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_constructorNotFound_throwsRuntimeException() {
//         try (MockedStatic<ReflectionUtils> mocked = mockStatic(ReflectionUtils.class)) {
//             // Normal flow up to constructor lookup
//             mocked.when(() -> ReflectionUtils.getMethod(Class.class, "getRecordComponents")).thenCallRealMethod();
//             mocked.when(() -> ReflectionUtils.call(any(), eq("getType"))).thenCallRealMethod();
//             mocked.when(() -> ReflectionUtils.call(any(), eq("getName"))).thenCallRealMethod();
//             // Force constructor lookup to return null
//             mocked.when(() -> ReflectionUtils.getConstructor(eq(MismatchedRecord.class), any())).thenReturn(null);
//             JsonObject json = new JsonObject();
//             json.put("first", "X");
//             json.put("second", 5);
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(MismatchedRecord.class, json, resolver));
//             assertTrue(ex.getCause() instanceof NoSuchMethodException);
//         }
//     }

    /* --------------------------------------------------------------
    Group: getMethod returns null (method not found)
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_getMethodReturnsNull_throwsRuntimeException() {
//         try (MockedStatic<ReflectionUtils> mocked = mockStatic(ReflectionUtils.class)) {
//             // simulate missing method
//             mocked.when(() -> ReflectionUtils.getMethod(Class.class, "getRecordComponents")).thenReturn(null);
//             JsonObject json = new JsonObject();
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, json, resolver));
//             assertTrue(ex.getCause() instanceof NoSuchMethodException);
//         }
//     }

    /* --------------------------------------------------------------
    Group: Invocation of getRecordComponents throws exception
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_getRecordComponentsInvocationThrows_throwsRuntimeException() throws Exception {
//         Method faultyMethod = mock(Method.class);
//         when(faultyMethod.invoke(any())).thenThrow(new InvocationTargetException(new RuntimeException("boom")));
//         try (MockedStatic<ReflectionUtils> mocked = mockStatic(ReflectionUtils.class)) {
//             mocked.when(() -> ReflectionUtils.getMethod(Class.class, "getRecordComponents")).thenReturn(faultyMethod);
//             JsonObject json = new JsonObject();
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, json, resolver));
//             assertTrue(ex.getCause() instanceof InvocationTargetException);
//         }
//     }

    /* --------------------------------------------------------------
    Group: ReflectionUtils.call(getType) throws exception
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_reflectionCallGetTypeThrows_throwsRuntimeException() {
//         try (MockedStatic<ReflectionUtils> mocked = mockStatic(ReflectionUtils.class)) {
//             // getRecordComponents works normally (use real method)
//             mocked.when(() -> ReflectionUtils.getMethod(Class.class, "getRecordComponents")).thenCallRealMethod();
//             // First call to call("getType") throws
//             mocked.when(() -> ReflectionUtils.call(any(), eq("getType"))).thenThrow(new NoSuchMethodException("getType"));
//             // getName call not reached, but stub anyway
//             mocked.when(() -> ReflectionUtils.call(any(), eq("getName"))).thenReturn("name");
//             JsonObject json = new JsonObject();
//             json.put("name", "test");
//             json.put("age", 10);
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, json, resolver));
//             assertTrue(ex.getCause() instanceof NoSuchMethodException);
//         }
//     }

    /* --------------------------------------------------------------
    Group: ReflectionUtils.call(getName) throws exception
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_reflectionCallGetNameThrows_throwsRuntimeException() {
//         try (MockedStatic<ReflectionUtils> mocked = mockStatic(ReflectionUtils.class)) {
//             // getRecordComponents works normally
//             mocked.when(() -> ReflectionUtils.getMethod(Class.class, "getRecordComponents")).thenCallRealMethod();
//             // getType works
//             mocked.when(() -> ReflectionUtils.call(any(), eq("getType"))).thenReturn(String.class);
//             // getName throws
//             mocked.when(() -> ReflectionUtils.call(any(), eq("getName"))).thenThrow(new NoSuchMethodException("getName"));
//             JsonObject json = new JsonObject();
//             json.put("name", "test");
//             json.put("age", 10);
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, json, resolver));
//             assertTrue(ex.getCause() instanceof NoSuchMethodException);
//         }
//     }

    /* --------------------------------------------------------------
    Group: Resolver throws exception while converting value
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_resolverThrowsException_throwsRuntimeException() {
//         when(resolver.valueToTarget(any(JsonObject.class))).thenThrow(new RuntimeException("resolver failure"));
//         JsonObject json = new JsonObject();
//         json.put("name", "Eve");
//         json.put("age", 22);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, json, resolver));
//         assertTrue(ex.getCause() instanceof RuntimeException);
//         assertEquals("resolver failure", ex.getCause().getMessage());
//     }

    /* --------------------------------------------------------------
    Group: Record constructor throws exception
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_recordConstructorThrows_throwsRuntimeException() {
//         JsonObject json = new JsonObject();
//         json.put("msg", "boom");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(ExplodingRecord.class, json, resolver));
//         // The reflective call wraps the original RuntimeException in an InvocationTargetException
//         assertTrue((ex.getCause() instanceof InvocationTargetException) || (ex.getCause() instanceof RuntimeException));
//     }

    /* --------------------------------------------------------------
    Group: Null JsonObject argument
    --------------------------------------------------------------
     */
//     @Test
//     void newInstance_nullJsonObject_throwsRuntimeException() {
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Person.class, null, resolver));
//         assertTrue(ex.getCause() instanceof NullPointerException);
//     }
}