package ssg.pex.arithmetics.handler;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ssg.pex.ast.node.AstNode;
import ssg.pex.ast.node.BinaryOpNode;
import ssg.pex.ast.node.BoolLiteral;
import ssg.pex.ast.node.FloatLiteral;
import ssg.pex.ast.node.FunctionCallNode;
import ssg.pex.ast.node.IntLiteral;
import ssg.pex.ast.node.NullLiteral;
import ssg.pex.ast.node.Operator;
import ssg.pex.ast.node.StringLiteral;
import ssg.pex.ast.node.UnaryOpNode;
import ssg.pex.exec.ExecutionConfig;
import ssg.pex.exec.ExecutionContext;
import ssg.pex.exec.ExecutionEngine;
import ssg.pex.exec.ExecutionStatistics;
import ssg.pex.exec.FunctionRegistry;
import ssg.pex.exec.handler.BaseHandlerProvider;
import ssg.pex.result.Result;
import ssg.pex.scope.ScopeTree;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Direct {@code handle(node, ctx)} arm tests for the handlers the
 * {@link ArithmeticHandlerProvider} dispatcher does not route to (the int /
 * float handlers are called through their static compute methods) plus the
 * failure / defensive arms the engine path cannot reach. Uses a real
 * {@link ExecutionContext} wired to the engine so operand evaluation works.
 */
@DisplayName("Arithmetic handlers — direct handle() arms")
class ArithmeticHandlerDirectTest {

    private ExecutionEngine engine;
    private ExecutionContext ctx;

    @BeforeEach
    void setUp() {
        engine = ExecutionEngine.builder()
                .plugin(new BaseHandlerProvider())
                .loadPlugins()
                .build();
        ctx = new ExecutionContext(
                new ScopeTree(),
                engine.functions(),
                engine.handlers(),
                new ExecutionStatistics(),
                ExecutionConfig.defaults(),
                List.of(),
                engine);
    }

    @AfterEach
    void tearDown() {
        engine.close();
    }

    private Result<Object> run(Object node) {
        return engine.execute((AstNode) node);
    }

    /** FunctionCallNode that always fails execution (unknown function). */
    private AstNode failingNode() {
        return new FunctionCallNode("no_such_function_zz", List.of(new IntLiteral(1)));
    }

    /** int(...) — evaluates to a java.lang.Integer (the engine's literals are long). */
    private AstNode intFn() {
        return new FunctionCallNode("int", List.of(new IntLiteral(5)));
    }

    /** float(...) — evaluates to a java.lang.Float. */
    private AstNode floatFn() {
        return new FunctionCallNode("float", List.of(new IntLiteral(3)));
    }

    // ── IntArithmeticHandler.handle ──

    @Test
    @DisplayName("int handle: Integer+Integer, Integer+Long, TYPE_ERROR, HANDLER_ERROR, failures")
    void intHandleArms() {
        var handler = new IntArithmeticHandler();

        // Integer + Integer (via int() conversion)
        var ii = handler.handle(new BinaryOpNode(intFn(), Operator.PLUS, intFn()), ctx);
        assertThat(ii.isSuccess()).isTrue();
        assertThat(((Number) ii.value()).intValue()).isEqualTo(10);

        // Integer + Long (engine literals evaluate to long)
        var il = handler.handle(new BinaryOpNode(intFn(), Operator.MULTIPLY, new IntLiteral(4)), ctx);
        assertThat(il.isSuccess()).isTrue();

        // TYPE_ERROR: string operand (null goes through typeName(null))
        assertThat(handler.handle(new BinaryOpNode(new StringLiteral("a"), Operator.PLUS, new IntLiteral(1)), ctx)
                .isFailure()).isTrue();
        assertThat(handler.handle(new BinaryOpNode(new NullLiteral(), Operator.PLUS, new IntLiteral(1)), ctx)
                .isFailure()).isTrue();

        // HANDLER_ERROR: not a BinaryOpNode
        assertThat(handler.handle(new IntLiteral(1), ctx).error().code()).isEqualTo("HANDLER_ERROR");

        // operand evaluation failures propagate
        assertThat(handler.handle(new BinaryOpNode(failingNode(), Operator.PLUS, new IntLiteral(1)), ctx).isFailure()).isTrue();
        assertThat(handler.handle(new BinaryOpNode(new IntLiteral(1), Operator.PLUS, failingNode()), ctx).isFailure()).isTrue();
    }

    // ── FloatArithmeticHandler.handle ──

    @Test
    @DisplayName("float handle: float-only path, double path, TYPE_ERROR, HANDLER_ERROR, failures")
    void floatHandleArms() {
        var handler = new FloatArithmeticHandler();

        // both float → computeFloat
        var ff = handler.handle(new BinaryOpNode(floatFn(), Operator.MULTIPLY, floatFn()), ctx);
        assertThat(ff.isSuccess()).isTrue();
        assertThat(ff.value()).isInstanceOf(Float.class);

        // double involved → computeDouble (engine float literals are doubles)
        var fd = handler.handle(new BinaryOpNode(floatFn(), Operator.PLUS, new FloatLiteral(1.5)), ctx);
        assertThat(fd.isSuccess()).isTrue();
        assertThat(((Number) fd.value()).doubleValue()).isEqualTo(4.5);

        // TYPE_ERROR (string and null operands — null exercises typeName(null))
        // + HANDLER_ERROR + failures
        assertThat(handler.handle(new BinaryOpNode(new StringLiteral("a"), Operator.PLUS, new FloatLiteral(1.0)), ctx)
                .isFailure()).isTrue();
        assertThat(handler.handle(new BinaryOpNode(new NullLiteral(), Operator.PLUS, new FloatLiteral(1.0)), ctx)
                .isFailure()).isTrue();
        assertThat(handler.handle(new NullLiteral(), ctx).error().code()).isEqualTo("HANDLER_ERROR");
        assertThat(handler.handle(new BinaryOpNode(failingNode(), Operator.PLUS, new FloatLiteral(1.0)), ctx).isFailure()).isTrue();
        assertThat(handler.handle(new BinaryOpNode(new FloatLiteral(1.0), Operator.PLUS, failingNode()), ctx).isFailure()).isTrue();
    }

    // ── BitwiseHandler.handle ──

    @Test
    @DisplayName("bitwise handle: int path, float rejection, string rejection, unary arms")
    void bitwiseHandleArms() {
        var handler = new BitwiseHandler();

        // Integer + Integer through handle() → computeInt
        var ii = handler.handle(new BinaryOpNode(intFn(), Operator.BIT_AND, intFn()), ctx);
        assertThat(ii.isSuccess()).isTrue();

        // float operand → TYPE_ERROR
        assertThat(handler.handle(new BinaryOpNode(new FloatLiteral(1.5), Operator.BIT_AND, new IntLiteral(1)), ctx)
                .isFailure()).isTrue();
        // non-Number operand → TYPE_ERROR
        assertThat(handler.handle(new BinaryOpNode(new StringLiteral("a"), Operator.BIT_AND, new IntLiteral(1)), ctx)
                .isFailure()).isTrue();
        // HANDLER_ERROR
        assertThat(handler.handle(new IntLiteral(1), ctx).error().code()).isEqualTo("HANDLER_ERROR");

        // unary: non-BIT_NOT → UNSUPPORTED_OP
        assertThat(handler.handle(new UnaryOpNode(Operator.NOT, new IntLiteral(1), true), ctx)
                .error().code()).isEqualTo("UNSUPPORTED_OP");
        // BIT_NOT on float / string → TYPE_ERROR
        assertThat(handler.handle(new UnaryOpNode(Operator.BIT_NOT, new FloatLiteral(1.0), true), ctx).isFailure()).isTrue();
        assertThat(handler.handle(new UnaryOpNode(Operator.BIT_NOT, new StringLiteral("a"), true), ctx).isFailure()).isTrue();
        // operand failure propagates
        assertThat(handler.handle(new UnaryOpNode(Operator.BIT_NOT, failingNode(), true), ctx).isFailure()).isTrue();
        // Integer operand arm (engine literals are long — int() yields Integer)
        var intNot = handler.handle(new UnaryOpNode(Operator.BIT_NOT, intFn(), true), ctx);
        assertThat(intNot.isSuccess()).isTrue();
        assertThat(intNot.value()).isEqualTo(~5);
    }

    // ── BooleanHandler.handle ──

    @Test
    @DisplayName("boolean handle: failure propagation and unsupported unary arm")
    void booleanHandleArms() {
        var handler = new BooleanHandler();

        // left failure propagates from handleBinary
        assertThat(handler.handle(new BinaryOpNode(failingNode(), Operator.AND, new BoolLiteral(true)), ctx)
                .isFailure()).isTrue();
        // unsupported unary arm (everything but NOT)
        assertThat(handler.handle(new UnaryOpNode(Operator.BIT_NOT, new BoolLiteral(true), true), ctx)
                .error().code()).isEqualTo("UNSUPPORTED_OP");
    }

    // ── ComparisonHandler.handle ──

    @Test
    @DisplayName("comparison handle: failure propagation, string ordering arms, unsupported op")
    void comparisonHandleArms() {
        var handler = new ComparisonHandler();

        // left and right failure propagate from handle()
        assertThat(handler.handle(new BinaryOpNode(failingNode(), Operator.LT, new IntLiteral(1)), ctx)
                .isFailure()).isTrue();
        assertThat(handler.handle(new BinaryOpNode(new IntLiteral(1), Operator.LT, failingNode()), ctx)
                .isFailure()).isTrue();
        // non-comparison operator on numbers → UNSUPPORTED_OP
        assertThat(ComparisonHandler.compare(1L, 2L, Operator.PLUS).isFailure()).isTrue();
        // HANDLER_ERROR: not a BinaryOpNode
        assertThat(handler.handle(new IntLiteral(1), ctx).error().code()).isEqualTo("HANDLER_ERROR");

        // string ordering arms through the public compare()
        assertThat(ComparisonHandler.compare("a", "a", Operator.EQ).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare("a", "b", Operator.NEQ).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare("a", "a", Operator.LE).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare("b", "a", Operator.GE).value()).isEqualTo(true);
        assertThat(ComparisonHandler.compare("a", "b", Operator.PLUS).isFailure()).isTrue();
    }

    // ── Dispatcher defensive arms (through the registered handler) ──

    @Test
    @DisplayName("dispatcher: HANDLER_ERROR arms when handed a wrong node type")
    void dispatcherDefensiveArms() {
        assertThat(engine.handlers().getHandler(BinaryOpNode.class).handle(new IntLiteral(1), ctx)
                .error().code()).isEqualTo("HANDLER_ERROR");
        assertThat(engine.handlers().getHandler(UnaryOpNode.class).handle(new IntLiteral(1), ctx)
                .error().code()).isEqualTo("HANDLER_ERROR");
    }

    // ── Provider-only operand kinds (through the engine) ──

    @Test
    @DisplayName("dispatchArithmetic: Integer+Integer and the float-only computeFloat path")
    void providerOperandKinds() {
        // Integer + Integer → computeInt branch
        var ii = run(new BinaryOpNode(intFn(), Operator.PLUS, intFn()));
        assertThat(ii.isSuccess()).isTrue();

        // Float + Float (no double involved) → computeFloat branch
        var ff = run(new BinaryOpNode(floatFn(), Operator.PLUS, floatFn()));
        assertThat(ff.isSuccess()).isTrue();
        assertThat(ff.value()).isInstanceOf(Float.class);
    }

    @Test
    @DisplayName("handleUnaryArithmetic: TYPE_ERROR arms for string operands")
    void unaryArithmeticTypeErrors() {
        assertThat(run(new UnaryOpNode(Operator.PLUS, new StringLiteral("x"), true)).isFailure()).isTrue();
        assertThat(run(new UnaryOpNode(Operator.MINUS, new StringLiteral("x"), true)).isFailure()).isTrue();
    }

    // ── Math function error arms (through the engine) ──

    @Test
    @DisplayName("math functions: arity and type error arms")
    void mathFunctionErrorArms() {
        // wrong arity
        assertThat(run(new FunctionCallNode("max", List.of(new IntLiteral(1)))).isFailure()).isTrue();
        assertThat(run(new FunctionCallNode("pow", List.of())).isFailure()).isTrue();
        // wrong types
        assertThat(run(new FunctionCallNode("max", List.of(new StringLiteral("a"), new StringLiteral("b")))).isFailure()).isTrue();
        assertThat(run(new FunctionCallNode("sqrt", List.of(new StringLiteral("a")))).isFailure()).isTrue();
        // happy path for the NumberBinary implementations (max/min)
        assertThat(((Number) run(new FunctionCallNode("max", List.of(new IntLiteral(3), new IntLiteral(9)))).value()).longValue()).isEqualTo(9L);
        assertThat(((Number) run(new FunctionCallNode("min", List.of(new IntLiteral(3), new IntLiteral(9)))).value()).longValue()).isEqualTo(3L);

        // the engine validates arity before the factory runs — invoke the
        // native implementations directly for the factories' own error arms
        var registry = new FunctionRegistry();
        ssg.pex.arithmetics.function.MathFunctions
                .register(new ssg.pex.spi.PluginContext(new ssg.pex.exec.HandlerRegistry(), registry, null));
        assertThat(registry.lookup("pow").orElseThrow().nativeImpl().invoke(List.of(1), null).isFailure()).isTrue();
        assertThat(registry.lookup("pow").orElseThrow().nativeImpl().invoke(List.of("a", "b"), null).isFailure()).isTrue();
        assertThat(registry.lookup("abs").orElseThrow().nativeImpl().invoke(List.of(1, 2), null).isFailure()).isTrue();
        assertThat(registry.lookup("abs").orElseThrow().nativeImpl().invoke(List.of("x"), null).isFailure()).isTrue();
    }

    // ── Numeric promotion error arms ──

    @Test
    @DisplayName("numeric promotion: non-numeric target/value/type → IllegalArgumentException")
    void numericPromotionErrors() {
        assertThatThrownBy(() -> ssg.pex.arithmetics.type.NumericPromotion.promoteValue(1, ssg.pex.type.PexType.STRING))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ssg.pex.arithmetics.type.NumericPromotion.promoteValue("x", ssg.pex.type.PexType.INT))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ssg.pex.arithmetics.type.NumericPromotion.inferNumericType("x"))
                .isInstanceOf(IllegalArgumentException.class);
        // promote() rejects non-numeric PexTypes up front
        assertThatThrownBy(() -> ssg.pex.arithmetics.type.NumericPromotion.promote(ssg.pex.type.PexType.STRING, ssg.pex.type.PexType.INT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("radix literal: non-standard radix falls back to Long.toString")
    void radixLiteralDefaultRadix() {
        var node = new ssg.pex.arithmetics.ast.RadixLiteralNode(255L, 3, "0t2220");
        assertThat(node.toRadixString()).isEqualTo(Long.toString(255L, 3));
    }
}
