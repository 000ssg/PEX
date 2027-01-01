package ssg.pex.arithmetics.handler;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ssg.pex.ast.node.BinaryOpNode;
import ssg.pex.ast.node.BoolLiteral;
import ssg.pex.ast.node.FloatLiteral;
import ssg.pex.ast.node.IntLiteral;
import ssg.pex.ast.node.Operator;
import ssg.pex.ast.node.StringLiteral;
import ssg.pex.ast.node.UnaryOpNode;
import ssg.pex.exec.ExecutionEngine;
import ssg.pex.exec.handler.BaseHandlerProvider;
import ssg.pex.result.Result;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Drives every dispatch branch of {@link ArithmeticHandlerProvider} through
 * a real {@link ExecutionEngine} (the arithmetics plugin is loaded via the
 * service loader, so its dispatching handlers — and the handlers they route
 * to — are what execute these ASTs).
 */
@DisplayName("ArithmeticHandlerProvider dispatch")
class ArithmeticHandlerProviderTest {

    private ExecutionEngine engine;

    @BeforeEach
    void setUp() {
        engine = ExecutionEngine.builder()
                .plugin(new BaseHandlerProvider())
                .loadPlugins()
                .build();
    }

    @AfterEach
    void tearDown() {
        engine.close();
    }

    private Result<Object> run(Object node) {
        return engine.execute((ssg.pex.ast.node.AstNode) node);
    }

    // ── Arithmetic dispatch ──

    @Test
    @DisplayName("int arithmetic: + - * / %")
    void intArithmetic() {
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(7), Operator.PLUS, new IntLiteral(5))))).isEqualTo(12L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(7), Operator.MINUS, new IntLiteral(5))))).isEqualTo(2L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(7), Operator.MULTIPLY, new IntLiteral(5))))).isEqualTo(35L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(7), Operator.DIVIDE, new IntLiteral(2))))).isEqualTo(3L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(7), Operator.MODULO, new IntLiteral(5))))).isEqualTo(2L);
    }

    @Test
    @DisplayName("float arithmetic wins over the integer path")
    void floatArithmetic() {
        // double + long → float handler
        var add = run(new BinaryOpNode(new FloatLiteral(1.5), Operator.PLUS, new IntLiteral(1)));
        assertThat(add.isSuccess()).isTrue();
        assertThat(((Number) add.value()).doubleValue()).isEqualTo(2.5);

        // float - float, * / % on the double path
        assertThat(((Number) run(new BinaryOpNode(new FloatLiteral(2.5), Operator.MINUS, new FloatLiteral(0.5))).value()).doubleValue()).isEqualTo(2.0);
        assertThat(((Number) run(new BinaryOpNode(new FloatLiteral(2.5), Operator.MULTIPLY, new FloatLiteral(2.0))).value()).doubleValue()).isEqualTo(5.0);
        assertThat(((Number) run(new BinaryOpNode(new FloatLiteral(5.0), Operator.DIVIDE, new FloatLiteral(2.0))).value()).doubleValue()).isEqualTo(2.5);
        assertThat(((Number) run(new BinaryOpNode(new FloatLiteral(5.0), Operator.MODULO, new FloatLiteral(3.0))).value()).doubleValue()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("non-numeric operands → TYPE_ERROR")
    void nonNumericOperandsFail() {
        var r = run(new BinaryOpNode(new StringLiteral("a"), Operator.PLUS, new StringLiteral("b")));
        assertThat(r.isSuccess()).isFalse();
        assertThat(r.error().code()).isEqualTo("TYPE_ERROR");
    }

    @Test
    @DisplayName("a failing left operand propagates the failure")
    void failingLeftOperandPropagates() {
        var unknown = new ssg.pex.ast.node.FunctionCallNode("no_such_function_zz", java.util.List.of(new IntLiteral(1)));
        var r = run(new BinaryOpNode(unknown, Operator.PLUS, new IntLiteral(1)));
        assertThat(r.isSuccess()).isFalse();
    }

    @Test
    @DisplayName("a non-arithmetic binary operator → UNSUPPORTED_OP")
    void unsupportedBinaryOperator() {
        var r = run(new BinaryOpNode(new IntLiteral(1), Operator.ASSIGN, new IntLiteral(2)));
        assertThat(r.isSuccess()).isFalse();
        assertThat(r.error().code()).isEqualTo("UNSUPPORTED_OP");
    }

    // ── Comparison dispatch ──

    @Test
    @DisplayName("all six comparison operators")
    void comparisonOperators() {
        assertThat(boolOf(run(new BinaryOpNode(new IntLiteral(1), Operator.EQ, new IntLiteral(1))))).isTrue();
        assertThat(boolOf(run(new BinaryOpNode(new IntLiteral(1), Operator.NEQ, new IntLiteral(2))))).isTrue();
        assertThat(boolOf(run(new BinaryOpNode(new IntLiteral(1), Operator.LT, new IntLiteral(2))))).isTrue();
        assertThat(boolOf(run(new BinaryOpNode(new IntLiteral(2), Operator.GT, new IntLiteral(1))))).isTrue();
        assertThat(boolOf(run(new BinaryOpNode(new IntLiteral(1), Operator.LE, new IntLiteral(1))))).isTrue();
        assertThat(boolOf(run(new BinaryOpNode(new IntLiteral(2), Operator.GE, new IntLiteral(1))))).isTrue();
    }

    // ── Logical dispatch (short-circuit arms) ──

    @Test
    @DisplayName("AND: both short-circuit arms")
    void andShortCircuits() {
        // left true → right evaluated
        assertThat(boolOf(run(new BinaryOpNode(new BoolLiteral(true), Operator.AND, new BoolLiteral(true))))).isTrue();
        // left false → right not evaluated
        assertThat(boolOf(run(new BinaryOpNode(new BoolLiteral(false), Operator.AND, new BoolLiteral(true))))).isFalse();
    }

    @Test
    @DisplayName("OR: both short-circuit arms")
    void orShortCircuits() {
        // left true → right not evaluated
        assertThat(boolOf(run(new BinaryOpNode(new BoolLiteral(true), Operator.OR, new BoolLiteral(false))))).isTrue();
        // left false → right evaluated
        assertThat(boolOf(run(new BinaryOpNode(new BoolLiteral(false), Operator.OR, new BoolLiteral(true))))).isTrue();
        assertThat(boolOf(run(new BinaryOpNode(new BoolLiteral(false), Operator.OR, new BoolLiteral(false))))).isFalse();
    }

    @Test
    @DisplayName("NOT unary")
    void notUnary() {
        assertThat(boolOf(run(new UnaryOpNode(Operator.NOT, new BoolLiteral(true), true)))).isFalse();
        assertThat(boolOf(run(new UnaryOpNode(Operator.NOT, new BoolLiteral(false), true)))).isTrue();
    }

    // ── Bitwise dispatch ──

    @Test
    @DisplayName("binary bitwise ops: & | ^ << >> >>>")
    void bitwiseOperators() {
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(12), Operator.BIT_AND, new IntLiteral(10))))).isEqualTo(8L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(12), Operator.BIT_OR, new IntLiteral(10))))).isEqualTo(14L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(12), Operator.BIT_XOR, new IntLiteral(10))))).isEqualTo(6L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(1), Operator.SHIFT_LEFT, new IntLiteral(3))))).isEqualTo(8L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(8), Operator.SHIFT_RIGHT, new IntLiteral(1))))).isEqualTo(4L);
        assertThat(longOf(run(new BinaryOpNode(new IntLiteral(-8), Operator.UNSIGNED_SHIFT_RIGHT, new IntLiteral(1))))).isEqualTo(0x7FFFFFFFFFFFFFFCL);
    }

    @Test
    @DisplayName("BIT_NOT unary")
    void bitNotUnary() {
        var r = run(new UnaryOpNode(Operator.BIT_NOT, new IntLiteral(5), true));
        assertThat(r.isSuccess()).isTrue();
        assertThat(((Number) r.value()).longValue()).isEqualTo(~5L);
    }

    // ── Unary arithmetic dispatch ──

    @Test
    @DisplayName("unary minus/plus")
    void unaryArithmetic() {
        assertThat(longOf(run(new UnaryOpNode(Operator.MINUS, new IntLiteral(5), true)))).isEqualTo(-5L);
        assertThat(longOf(run(new UnaryOpNode(Operator.PLUS, new IntLiteral(5), true)))).isEqualTo(5L);
    }

    @Test
    @DisplayName("unsupported unary operator → UNSUPPORTED_OP")
    void unsupportedUnaryOperator() {
        var r = run(new UnaryOpNode(Operator.ASSIGN, new IntLiteral(1), true));
        assertThat(r.isSuccess()).isFalse();
        assertThat(r.error().code()).isEqualTo("UNSUPPORTED_OP");
    }

    // ── Handlers' remaining compute arms (direct static calls) ──

    @Test
    @DisplayName("int compute: overflow, division by zero, non-arithmetic op")
    void intComputeEdgeArms() {
        assertThat(IntArithmeticHandler.computeInt(1, 1, Operator.PLUS).value()).isEqualTo(2);
        // int overflow promotes to long instead of failing
        assertThat(IntArithmeticHandler.computeInt(Integer.MAX_VALUE, 1, Operator.PLUS).value()).isEqualTo(2147483648L);
        assertThat(IntArithmeticHandler.computeInt(1, 0, Operator.DIVIDE).error().code()).isEqualTo("DIVISION_BY_ZERO");
        assertThat(IntArithmeticHandler.computeInt(1, 0, Operator.MODULO).error().code()).isEqualTo("DIVISION_BY_ZERO");
        assertThat(IntArithmeticHandler.computeInt(1, 2, Operator.EQ).isFailure()).isTrue();

        assertThat(IntArithmeticHandler.computeLong(Long.MAX_VALUE, 2L, Operator.MULTIPLY).isFailure()).isTrue();
        assertThat(IntArithmeticHandler.computeLong(1L, Long.MIN_VALUE, Operator.MINUS).isFailure()).isTrue();
        assertThat(IntArithmeticHandler.computeLong(5L, 0L, Operator.DIVIDE).error().code()).isEqualTo("DIVISION_BY_ZERO");
        assertThat(IntArithmeticHandler.computeLong(5L, 0L, Operator.MODULO).error().code()).isEqualTo("DIVISION_BY_ZERO");
        assertThat(IntArithmeticHandler.computeLong(1L, 2L, Operator.EQ).isFailure()).isTrue();
    }

    @Test
    @DisplayName("float compute: float and double variants incl. division by zero")
    void floatComputeEdgeArms() {
        assertThat(((Number) FloatArithmeticHandler.computeFloat(1.5f, 0.5f, Operator.MULTIPLY).value()).floatValue()).isEqualTo(0.75f);
        // IEEE 754: division by zero yields Infinity, not a failure
        assertThat(((Number) FloatArithmeticHandler.computeFloat(1.0f, 0.0f, Operator.DIVIDE).value()).floatValue()).isEqualTo(Float.POSITIVE_INFINITY);
        assertThat(FloatArithmeticHandler.computeFloat(5.0f, 2.0f, Operator.MODULO).value()).isNotNull();
        assertThat(FloatArithmeticHandler.computeFloat(1.0f, 2.0f, Operator.EQ).isFailure()).isTrue();

        assertThat(((Number) FloatArithmeticHandler.computeDouble(1.5, 2.0, Operator.PLUS).value()).doubleValue()).isEqualTo(3.5);
        assertThat(((Number) FloatArithmeticHandler.computeDouble(1.0, 0.0, Operator.DIVIDE).value()).doubleValue()).isEqualTo(Double.POSITIVE_INFINITY);
        assertThat(FloatArithmeticHandler.computeDouble(5.0, 2.0, Operator.MODULO).value()).isNotNull();
        assertThat(FloatArithmeticHandler.computeDouble(1.0, 2.0, Operator.EQ).isFailure()).isTrue();
    }

    @Test
    @DisplayName("bitwise compute: int and long variants")
    void bitwiseComputeArms() {
        assertThat(((Number) BitwiseHandler.computeInt(12, 10, Operator.BIT_AND).value()).intValue()).isEqualTo(8);
        assertThat(((Number) BitwiseHandler.computeInt(1, 3, Operator.SHIFT_LEFT).value()).intValue()).isEqualTo(8);
        assertThat(((Number) BitwiseHandler.computeInt(12, 10, Operator.UNSIGNED_SHIFT_RIGHT).value()).intValue()).isNotNegative();
        assertThat(BitwiseHandler.computeInt(1, 2, Operator.EQ).isFailure()).isTrue();

        assertThat(((Number) BitwiseHandler.computeLong(12L, 10L, Operator.BIT_XOR).value()).longValue()).isEqualTo(6L);
        assertThat(((Number) BitwiseHandler.computeLong(1L, 3L, Operator.SHIFT_RIGHT).value()).longValue()).isEqualTo(0L);
        assertThat(BitwiseHandler.computeLong(1L, 2L, Operator.EQ).isFailure()).isTrue();
    }

    @Test
    @DisplayName("comparison compute: numbers and strings")
    void comparisonComputeArms() {
        assertThat(ComparisonHandler.compare(1L, 2L, Operator.LT).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare(1.5, 1.5, Operator.EQ).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare("a", "b", Operator.LT).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare("a", "b", Operator.GT).value()).isEqualTo(false);
        // cross-type: EQ/NEQ fall back to equals, other operators fail
        assertThat(ComparisonHandler.compare(true, 1L, Operator.EQ).value()).isEqualTo(false);
        assertThat(ComparisonHandler.compare(true, 1L, Operator.NEQ).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare(true, 1L, Operator.LT).isFailure()).isTrue();
        // null handling
        assertThat(ComparisonHandler.compare(null, null, Operator.EQ).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare(null, 1L, Operator.LT).isFailure()).isTrue();
    }

    private static Long longOf(Result<Object> r) {
        assertThat(r.isSuccess()).isTrue();
        return ((Number) r.value()).longValue();
    }

    private static Boolean boolOf(Result<Object> r) {
        assertThat(r.isSuccess()).isTrue();
        return (Boolean) r.value();
    }
}
