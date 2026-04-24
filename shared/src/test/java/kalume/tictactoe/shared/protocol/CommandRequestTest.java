package kalume.tictactoe.shared.protocol;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CommandRequest — Protocol")
class CommandRequestTest {

    @Nested
    @DisplayName("Construction with all CommandTypes")
    class Construction {

        @ParameterizedTest(name = "CommandRequest with type {0} should construct correctly")
        @EnumSource(CommandType.class)
        @DisplayName("Every CommandType can be used in a CommandRequest")
        void shouldConstructWithEveryCommandType(CommandType type) {
            Map<String, String> payload = Map.of("key", "value");
            CommandRequest request = new CommandRequest(type, payload, "MSG_1");

            assertThat(request.getType()).isEqualTo(type);
            assertThat(request.getParam("key")).isEqualTo("value");
            assertThat(request.getMessageId()).isEqualTo("MSG_1");
        }
    }

    @Nested
    @DisplayName("Payload Immutability")
    class Immutability {

        @Test
        @DisplayName("getPayload() returns an unmodifiable map")
        void payloadShouldBeUnmodifiable() {
            CommandRequest request = new CommandRequest(
                CommandType.MOVE, Map.of("row", "0"), null
            );

            assertThatThrownBy(() -> request.getPayload().put("hack", "value"))
                .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        @DisplayName("Class is declared final")
        void classShouldBeFinal() {
            assertThat(java.lang.reflect.Modifier.isFinal(CommandRequest.class.getModifiers())).isTrue();
        }
    }

    @Nested
    @DisplayName("Null Handling")
    class NullHandling {

        @Test
        @DisplayName("Null payload is treated as empty map")
        void nullPayloadShouldBeEmptyMap() {
            CommandRequest request = new CommandRequest(CommandType.LIST_GAMES, null);
            assertThat(request.getPayload()).isEmpty();
        }

        @Test
        @DisplayName("Null messageId is allowed")
        void nullMessageIdShouldBeAllowed() {
            CommandRequest request = new CommandRequest(CommandType.LIST_GAMES, Map.of());
            assertThat(request.getMessageId()).isNull();
        }

        @Test
        @DisplayName("getParam for non-existent key returns null")
        void getParamMissingShouldReturnNull() {
            CommandRequest request = new CommandRequest(CommandType.MOVE, Map.of());
            assertThat(request.getParam("nonexistent")).isNull();
        }
    }
}
