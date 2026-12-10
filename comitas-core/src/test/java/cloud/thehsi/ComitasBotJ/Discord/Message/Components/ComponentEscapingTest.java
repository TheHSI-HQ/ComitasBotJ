package cloud.thehsi.ComitasBotJ.Discord.Message.Components;

import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Component;
import cloud.thehsi.ComitasBotJ.API.Discord.Message.Components.Style;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComponentEscapingTest {
    @Test
    void textIsEscaped() {
        assertEquals("a\\-b \\*c\\* \\_d\\_", ComponentParser.parseComponent(Component.text("a-b *c* _d_")));
    }

    @Test
    void inlineCodeIsNotEscaped() {
        assertEquals("`a-b *c* x_y`", ComponentParser.parseComponent(Component.text("a-b *c* x_y", Style.CODE)));
    }

    @Test
    void codeBlocksAreNotEscaped() {
        assertEquals("```int a = b - c; // (x)\n```",
                ComponentParser.parseComponent(Component.text("int a = b - c; // (x)", Style.CODE_BLOCK)));
    }

    @Test
    void styleSetAfterTheContentCounts() {
        assertEquals("`a-b`", ComponentParser.parseComponent(Component.text("a-b").style(Style.CODE)));
        // And the other way around: no longer code, escaped again
        assertEquals("a\\-b", ComponentParser.parseComponent(Component.text("a-b", Style.CODE).style(Style.RESET)));
    }

    @Test
    void codeInsideAppendedComponents() {
        Component message = Component.text("Run ")
                .append(Component.text("/ftest voice-join", Style.CODE))
                .append(Component.text(" - or not"));
        assertEquals("Run `/ftest voice-join` \\- or not", ComponentParser.parseComponent(message));
    }

    @Test
    void rawContentIsNeverEscaped() {
        assertEquals("**bold** - raw", ComponentParser.parseComponent(Component.raw("**bold** - raw")));
        assertEquals("a-b", ComponentParser.parseComponent(Component.text("ignored").rawContent("a-b")));
    }

    @Test
    void copiesKeepTheEscaping() {
        Component original = Component.text("a-b");
        assertEquals("a\\-b", new Component(original).content());
        assertEquals("a-b", new Component(original).style(Style.CODE).content());
    }
}
