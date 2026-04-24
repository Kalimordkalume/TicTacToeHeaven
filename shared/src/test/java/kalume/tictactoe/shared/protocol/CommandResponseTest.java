package kalume.tictactoe.shared.protocol;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CommandResponse — Protocol")
class CommandResponseTest {

    @Nested
    @DisplayName("Factory Methods")
    class FactoryMethods {

        @Test
        @DisplayName("ok() creates response with OK status and empty payload")
        void okShouldHaveOkStatusAndEmptyPayload() {
            CommandResponse response = CommandResponse.ok();
            assertThat(response.getStatus()).isEqualTo(StatusCode.OK);
            assertThat(response.getPayload()).isEmpty();
        }

        @Test
        @DisplayName("ok(payload) creates response with OK status and given payload")
        void okWithPayloadShouldPreserveData() {
            Map<String, String> data = Map.of("sessionId", "abc-123");
            CommandResponse response = CommandResponse.ok(data);
            assertThat(response.getStatus()).isEqualTo(StatusCode.OK);
            assertThat(response.getPayload()).containsEntry("sessionId", "abc-123");
        }

        @Test
        @DisplayName("error(message) creates response with ERROR status")
        void errorShouldHaveErrorStatus() {
            CommandResponse response = CommandResponse.error("Something failed");
            assertThat(response.getStatus()).isEqualTo(StatusCode.ERROR);
            assertThat(response.getPayload()).containsEntry("error", "Something failed");
        }

        @Test
        @DisplayName("unauthorized(message) creates response with UNAUTHORIZED status")
        void unauthorizedShouldHaveUnauthorizedStatus() {
            CommandResponse response = CommandResponse.unauthorized("Not authenticated");
            assertThat(response.getStatus()).isEqualTo(StatusCode.UNAUTHORIZED);
            assertThat(response.getPayload()).containsEntry("error", "Not authenticated");
        }
    }

    @Nested
    @DisplayName("Payload Immutability")
    class Immutability {

        @Test
        @DisplayName("getPayload() returns an unmodifiable map")
        void payloadShouldBeUnmodifiable() {
            CommandResponse response = CommandResponse.ok(Map.of("key", "val"));
            assertThatThrownBy(() -> response.getPayload().put("hack", "value"))
                .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        @DisplayName("Class is declared final")
        void classShouldBeFinal() {
            assertThat(java.lang.reflect.Modifier.isFinal(CommandResponse.class.getModifiers())).isTrue();
        }
    }

    @Nested
    @DisplayName("MessageId Correlation")
    class MessageId {

        @Test
        @DisplayName("MessageId defaults to null")
        void messageIdDefaultsToNull() {
            CommandResponse response = CommandResponse.ok();
            assertThat(response.getMessageId()).isNull();
        }

        @Test
        @DisplayName("setMessageId correlates response with request")
        void setMessageIdShouldBeRetrievable() {
            CommandResponse response = CommandResponse.ok();
            response.setMessageId("MSG_42");
            assertThat(response.getMessageId()).isEqualTo("MSG_42");
        }
    }

    @Nested
    @DisplayName("All StatusCodes")
    class AllStatusCodes {

        @ParameterizedTest(name = "StatusCode.{0} exists in the enum")
        @EnumSource(StatusCode.class)
        @DisplayName("Every StatusCode is a valid enum constant")
        void everyStatusCodeShouldExist(StatusCode code) {
            assertThat(code).isNotNull();
            assertThat(StatusCode.valueOf(code.name())).isEqualTo(code);
        }
    }
}
