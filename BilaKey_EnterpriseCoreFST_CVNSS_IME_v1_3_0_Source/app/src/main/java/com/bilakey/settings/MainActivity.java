package com.bilakey.settings;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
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
        root.addView(title);

        TextView body = new TextView(this);
        body.setText("Gõ nhanh CVNSS4.0, xuất chuẩn tiếng Việt.\n\nPhiên bản: BilaKey 1.3.1 Enterprise Core FST\n\nDựa theo quy tắc CVNSS4.0 của hai tác giả Kiều Trường Lâm và Trần Tư Bình theo số 1850/2020/QTG từ Cục Bản quyền tác giả.\n\nBộ gõ này không thu thập bất cứ thông tin nào của người dùng, quyền riêng tư của bạn là trên hết.");
        body.setTextSize(16);
        body.setPadding(0, 16, 0, 24);
        root.addView(body);

        TextView step1 = new TextView(this);
        step1.setText("Bước 1: Bật bàn phím BilaKey trong cài đặt hệ thống");
        step1.setTextSize(14);
        step1.setTypeface(Typeface.DEFAULT_BOLD);
        step1.setPadding(0, 16, 0, 8);
        root.addView(step1);

        Button enableBtn = new Button(this);
        enableBtn.setText("Mở cài đặt bàn phím");
        enableBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS);
            startActivity(intent);
        });
        root.addView(enableBtn);

        TextView step2 = new TextView(this);
        step2.setText("Bước 2: Chọn BilaKey làm bàn phím mặc định");
        step2.setTextSize(14);
        step2.setTypeface(Typeface.DEFAULT_BOLD);
        step2.setPadding(0, 24, 0, 8);
        root.addView(step2);

        Button selectBtn = new Button(this);
        selectBtn.setText("Chọn bàn phím BilaKey");
        selectBtn.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        root.addView(selectBtn);

        setContentView(root);
    }
}
