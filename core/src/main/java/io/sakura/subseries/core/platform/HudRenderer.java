package io.sakura.subseries.core.platform;

/** Drawing calls the game side must supply. Colours are 0xAARRGGBB. */
public interface HudRenderer {
    void text(String text, float x, float y, float scale, int color);

    void rect(float x, float y, float width, float height, int color);

    void outline(float x, float y, float width, float height, float thickness, int color);

    /** Draws a world-space box, used by Hitboxes and ESP style modules. */
    void box(Vec3 min, Vec3 max, int color);

    void item(String itemId, float x, float y, float scale);

    float textWidth(String text, float scale);

    float screenWidth();

    float screenHeight();

    /** Draws nothing. Useful for tests and headless runs. */
    HudRenderer NOOP = new HudRenderer() {
        @Override
        public void text(String text, float x, float y, float scale, int color) {
        }

        @Override
        public void rect(float x, float y, float width, float height, int color) {
        }

        @Override
        public void outline(float x, float y, float width, float height, float thickness, int color) {
        }

        @Override
        public void box(Vec3 min, Vec3 max, int color) {
        }

        @Override
        public void item(String itemId, float x, float y, float scale) {
        }

        @Override
        public float textWidth(String text, float scale) {
            return text.length() * scale * 6.0F;
        }

        @Override
        public float screenWidth() {
            return 1920.0F;
        }

        @Override
        public float screenHeight() {
            return 1080.0F;
        }
    };
}
