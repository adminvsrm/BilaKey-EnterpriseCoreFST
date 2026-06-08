package com.bilakey.engine;

/** Immutable CoreSpec metadata for audit/build-gate validation. */
public final class RuleSpecVersion {
    public static final String VERSION = "1.2.4-google-grade-corespec";
    public static final String CVNSS_CONVERTER_VERSION = "4.1.0-pro";
    public static final String RULESET = "CVNSS4.0 official formula + 56-rime patch + GI/i reverse fix";
    public static final String ATTRIBUTION = "Dựa theo quy tắc CVNSS4.0 của hai tác giả Kiều Trường Lâm và Trần Tư Bình theo số 1850/2020/QTG từ Cục Bản quyền tác giả.";

    private RuleSpecVersion() {}
}
