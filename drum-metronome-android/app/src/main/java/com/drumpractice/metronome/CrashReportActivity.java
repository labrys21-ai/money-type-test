package com.drumpractice.metronome;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Shows the last crash report so it can be screenshotted or copied. */
public class CrashReportActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final String report = CrashStore.get(this);
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(pad, pad * 2, pad, pad);

        TextView title = new TextView(this);
        title.setText("앱이 멈춘 원인을 찾았어요.\n이 화면을 캡처하거나 '오류 내용 복사'를 눌러 보내주세요.");
        title.setTextColor(Color.parseColor("#14201a"));
        title.setTextSize(17);
        root.addView(title);

        LinearLayout buttons = new LinearLayout(this);
        Button copy = new Button(this);
        copy.setText("오류 내용 복사");
        copy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("crash", report == null ? "" : report));
            Toast.makeText(this, "복사했어요", Toast.LENGTH_SHORT).show();
        });
        Button retry = new Button(this);
        retry.setText("다시 실행");
        retry.setOnClickListener(v -> {
            CrashStore.clear(this);
            startActivity(new Intent(this, LauncherActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
        });
        buttons.addView(copy);
        buttons.addView(retry);
        root.addView(buttons);

        TextView body = new TextView(this);
        body.setText(report == null ? "저장된 오류가 없어요." : report);
        body.setTextIsSelectable(true);
        body.setTextColor(Color.parseColor("#14201a"));
        body.setTextSize(11);
        body.setTypeface(android.graphics.Typeface.MONOSPACE);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }
}
