package ssg.pex.arithmetics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ssg.pex.ast.node.BinaryOpNode;
import ssg.pex.ast.node.ExtensionNode;
import ssg.pex.ast.node.UnaryOpNode;
import ssg.pex.bnf.model.Grammar;
import ssg.pex.exec.FunctionRegistry;
import ssg.pex.exec.HandlerRegistry;
import ssg.pex.spi.PluginContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the plugin SPI surface of the arithmetics module: metadata,
 * initialization (handler + function + grammar registration) and the
 * provider caching behavior.
 */
@DisplayName("ArithmeticsPlugin")
class ArithmeticsPluginTest {

    private ArithmeticsPlugin plugin;
    private PluginContext ctx;

    @BeforeEach
    void setUp() {
        plugin = new ArithmeticsPlugin();
        ctx = new PluginContext(new HandlerRegistry(), new FunctionRegistry(), null);
    }

    @Test
    @DisplayName("metadata: name, load order, dialect")
    void metadata() {
        assertThat(plugin.name()).isEqualTo("arithmetics");
        assertThat(plugin.loadOrder()).isEqualTo(100);
        assertThat(plugin.dialectName()).isEqualTo("arithmetics");
    }

    @Test
    @DisplayName("initialize registers node handlers, functions and the grammar")
    void initialize_registersHandlersFunctionsAndGrammar() {
        plugin.initialize(ctx);

        // All three dispatch points are registered
        assertThat(ctx.handlerRegistry().hasHandler(BinaryOpNode.class)).isTrue();
        assertThat(ctx.handlerRegistry().hasHandler(UnaryOpNode.class)).isTrue();
        assertThat(ctx.handlerRegistry().hasHandler(ExtensionNode.class)).isTrue();

        // Representative functions from each function family
        assertThat(ctx.functionRegistry().hasFunction("sqrt")).isTrue();
        assertThat(ctx.functionRegistry().hasFunction("int")).isTrue();
        assertThat(ctx.functionRegistry().hasFunction("hex")).isTrue();

        // The expression grammar is installed
        assertThat(ctx.grammar()).isNotNull();
    }

    @Test
    @DisplayName("provideHandlers/provideGrammar cache a single instance")
    void providers_cacheInstances() {
        assertThat(plugin.provideHandlers()).isSameAs(plugin.provideHandlers());
        assertThat(plugin.provideGrammar()).isSameAs(plugin.provideGrammar());

        // initialize() reuses the cached instances — the registered handlers
        // are exactly the provided map's values
        plugin.initialize(ctx);
        var provided = plugin.provideHandlers();
        assertThat(ctx.handlerRegistry().getHandler(BinaryOpNode.class))
                .isSameAs(provided.get(BinaryOpNode.class));
        Grammar providedGrammar = plugin.provideGrammar();
        assertThat(ctx.grammar()).isSameAs(providedGrammar);
    }
}
