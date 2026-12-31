package xiao.bu.tv;

/** Screen-aware adaptive UI scale policy with 2D viewport & font-scale bounds. */
final class UiScalePolicy {
    private static final float CHANNEL_ROW_DP = 46f;
    private static final float ROW_PITCH_DP = 50f;
    private static final float DEFAULT_ROW_DP = 44f;

    private UiScalePolicy() { }

    static boolean isCustomPercent(String mode) {
        if (mode == null || !mode.matches("[1-9][0-9]{1,2}")) return false;
        int percent = Integer.parseInt(mode);
        return percent >= 10 && percent <= 300;
    }

    static float resolve(int width, int height, String mode, float diagonalInches, float density) {
        boolean tv = width > height && Math.max(width, height) >= 960;
        return resolve(width, height, mode, diagonalInches, density, density, tv, false);
    }

    static float resolve(int width, int height, String mode, float diagonalInches,
            float density, float scaledDensity, boolean isTelevision, boolean showLogos) {
        float dpiScale = Math.max(.1f, density);
        float fontRatio = Math.max(1f, Math.max(.1f, scaledDensity) / dpiScale);
        float preset = resolvePreset(mode);
        float baseline = viewportScale(width, height, dpiScale, fontRatio, isTelevision);
        if (width <= 0 || height <= 0) return round(baseline * preset);

        boolean autoMode = mode == null || mode.isEmpty() || "auto".equals(mode);
        int shortSide = Math.min(width, height);
        float minRows = autoMode ? 10f : 8f;
        float maxByHeight = Math.max(1f, shortSide - 16f * dpiScale)
                / (minRows * ROW_PITCH_DP * dpiScale);
        if (fontRatio > 1.15f) {
            maxByHeight = Math.min(maxByHeight,
                    maxByHeight * (1.15f / fontRatio));
        }

        float requiredTwoColDp = 312f + (showLogos ? 64f : 0f) + 112f * fontRatio;
        float maxWidthRatio = autoMode ? .58f : .78f;
        float maxByWidth = (width * maxWidthRatio) / (requiredTwoColDp * dpiScale);

        float maximum = Math.max(.50f, Math.min(maxByHeight, maxByWidth));
        float minLegible = autoMode
                ? Math.min(maximum, 20f / (14f * Math.max(.1f, scaledDensity)))
                : .45f;
        return round(Math.max(minLegible, Math.min(baseline * preset, maximum)));
    }

    private static float resolvePreset(String mode) {
        if ("small".equals(mode)) return .80f;
        if ("slightly_small".equals(mode)) return .90f;
        if ("large".equals(mode)) return 1.25f;
        if ("extra_large".equals(mode)) return 1.50f;
        if ("extra_extra_large".equals(mode)) return 2f;
        if (isCustomPercent(mode)) return Integer.parseInt(mode) / 100f;
        return 1f;
    }

    static float viewportScale(int width, int height, float density) {
        boolean tv = width > height && Math.max(width, height) >= 960;
        return viewportScale(width, height, Math.max(.1f, density), 1f, tv);
    }

    private static float viewportScale(int width, int height, float dpiScale,
            float fontRatio, boolean isTelevision) {
        if (width <= 0 || height <= 0) return DEFAULT_ROW_DP / CHANNEL_ROW_DP;
        int shortSide = Math.min(width, height);
        boolean tvLayout = isTelevision || (width > height && Math.max(width, height) >= 960);
        float rowPixels;
        if (tvLayout) {
            rowPixels = shortSide / 12.5f;
            if (fontRatio > 1f) {
                rowPixels /= (float) Math.sqrt(fontRatio);
            }
            float minRow = Math.max(DEFAULT_ROW_DP * dpiScale, 52f);
            float maxRow = shortSide / 10f;
            rowPixels = Math.max(minRow, Math.min(rowPixels, maxRow));
        } else {
            rowPixels = Math.max(DEFAULT_ROW_DP * dpiScale, Math.max(48f, shortSide / 12f));
            rowPixels = Math.min(rowPixels, shortSide / 8f);
        }
        return rowPixels / (CHANNEL_ROW_DP * dpiScale);
    }

    private static float round(float value) { return Math.round(value * 100f) / 100f; }
}
