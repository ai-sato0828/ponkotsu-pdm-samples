package example;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class NoticeSettings {
    public static final class PrivateField {
        private boolean isActive;

        public boolean isActive() {
            return isActive;
        }

        public void setActive(boolean active) {
            isActive = active;
        }
    }

    // 比較用。公開フィールドとgetterが別のJSON名になる。
    public static final class TwoNames {
        public boolean isActive;

        public boolean isActive() {
            return isActive;
        }

        public void setActive(boolean active) {
            isActive = active;
        }
    }

    public static final class Contract {
        private boolean active;

        @JsonProperty("isActive")
        public boolean isActive() {
            return active;
        }

        @JsonProperty("isActive")
        public void setActive(boolean active) {
            this.active = active;
        }
    }
}
