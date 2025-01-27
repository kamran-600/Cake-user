

class EnumUtils {
    companion object {
        enum class ChatType(val type: String) {
            Location("location"),
            Audio("audio"),
        }
    }

    enum class CallState(val value: String) {
        CONNECTING("1"),
        RINGING("0"),
        CONNECTED("3"),
        REJECTED("4"),
        DISCONNECTED("4"),
        NOT_ANSWERED("4"),
        BUSY("7")
    }

    enum class CallStatus(val value: String) {
        INCOMING("8"),
        OUTGOING("9"),
        REJOIN("10")
    }

    enum class CallType(val value: String) {
        AUDIO_CALL("0"),
        VIDEO_CALL("1")
    }

    enum class GroupCall(val value: String) {
        OneToOne("0"),
        OneToMany("1")
    }
}