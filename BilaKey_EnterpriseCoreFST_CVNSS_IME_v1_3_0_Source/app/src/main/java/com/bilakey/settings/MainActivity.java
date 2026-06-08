package com.bilakey.settings;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        TextView title = new TextView(this);
        title.setText("BilaKey");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView body = new TextView(this);
        body.setText("Gõ nhanh CVNSS4.0, xuất chuẩn tiếng Việt.\nBạn đang sử dụng phiên bản BilaKey 1.2.3 Google-Grade CoreSpec.\n\nDựa theo quy tắc CVNSS4.0 của hai tác giả Kiều Trường Lâm và Trần Tư Bình theo số 1850/2020/QTG từ Cục Bản quyền tác giả.");
        body.setTextSize(16);
        root.addView(title);
        root.addView(body);
        setContentView(root);
    }
}
