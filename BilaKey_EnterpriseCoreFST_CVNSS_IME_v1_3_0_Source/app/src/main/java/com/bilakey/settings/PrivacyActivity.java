package com.bilakey.settings;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Typeface;

public class PrivacyActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        TextView title = new TextView(this);
        title.setText("Quyền riêng tư");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView body = new TextView(this);
        body.setText("Bộ gõ này không thu thập bất cứ thông tin nào của người dùng, quyền riêng tư của bạn là trên hết.\nBilaKey xử lý nhập liệu trực tiếp trên thiết bị.");
        body.setTextSize(16);
        root.addView(title);
        root.addView(body);
        setContentView(root);
    }
}
