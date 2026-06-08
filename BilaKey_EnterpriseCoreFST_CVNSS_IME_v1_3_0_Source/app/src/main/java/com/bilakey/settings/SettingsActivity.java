package com.bilakey.settings;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Typeface;

public class SettingsActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        TextView title = new TextView(this);
        title.setText("Cài đặt BilaKey");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView body = new TextView(this);
        body.setText("VI: CVNSS4.0 → tiếng Việt Unicode.\nEN: tiếng Anh, tên riêng, email, URL, mật khẩu.");
        body.setTextSize(16);
        root.addView(title);
        root.addView(body);
        setContentView(root);
    }
}
