package com.mano.silah;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#14081A"), CARD = Color.parseColor("#2A1236"), PK = Color.parseColor("#FDA4AF"), TXT = Color.parseColor("#FFF0F5"), SUB = Color.parseColor("#C7A3BC"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), RED = Color.parseColor("#F87171");
    static final int[] FREQ = {7, 14, 30, 60, 90}; static final String[] FN = {"كل أسبوع", "كل أسبوعين", "كل شهر", "كل شهرين", "كل ٣ شهور"};
    SharedPreferences sp; JSONArray ppl; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    void save() { sp.edit().putString("p", ppl.toString()).apply(); render(); }
    long today() { Calendar c = Calendar.getInstance(); return (c.getTimeInMillis() + c.getTimeZone().getOffset(c.getTimeInMillis())) / 86400000L; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { ppl = new JSONArray(sp.getString("p", "[]")); } catch (Exception e) { ppl = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(body); setContentView(sv); render();
    }

    long overdue(JSONObject o) { return today() - (o.optLong("l") + FREQ[o.optInt("f")]); }

    void render() {
        body.removeAllViews(); body.addView(tv("💞 صلتي", 30, PK, true)); body.addView(tv("ما تنسى حد غالي: تذكير بمين لازم تكلمه وتسأل عليه", 14, SUB, false));
        List<JSONObject> l = new ArrayList<>(); int late = 0; for (int i = 0; i < ppl.length(); i++) { JSONObject o = ppl.optJSONObject(i); l.add(o); if (overdue(o) >= 0) late++; }
        Collections.sort(l, (a, b) -> Long.compare(overdue(b), overdue(a)));
        if (late > 0) body.addView(tv("⏰ " + late + " ناس وقت التواصل معاهم جه", 16, AMB, true), lp(14));
        if (l.isEmpty()) { TextView e = tv("👨‍👩‍👧\nأضف أهلك وأصحابك وحدد كل قد إيه\nتحب تتواصل معاهم.", 15, SUB, false); e.setGravity(Gravity.CENTER); body.addView(e, lp(40)); }
        for (final JSONObject o : l) {
            final int k = idx(o); long od = overdue(o), since = today() - o.optLong("l");
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(14), dp(16), dp(14)); c.setBackground(bg(CARD, 18));
            c.addView(tv(o.optString("n"), 18, TXT, true));
            c.addView(tv((since == 0 ? "كلمته النهاردة ✅" : "آخر تواصل من " + since + " يوم") + "  •  " + FN[o.optInt("f")], 13, od >= 0 ? RED : od >= -3 ? AMB : GRN, true), lp(3));
            LinearLayout r = new LinearLayout(this); r.setWeightSum(o.optString("t").isEmpty() ? 1 : 2);
            TextView done = tv("✔️ تواصلت", 14, Color.BLACK, true); done.setGravity(Gravity.CENTER); done.setPadding(dp(10), dp(10), dp(10), dp(10)); done.setBackground(bg(PK, 12)); done.setOnClickListener(v -> { try { o.put("l", today()); } catch (Exception e) {} save(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); r.addView(done, p);
            if (!o.optString("t").isEmpty()) { TextView call = tv("📞 اتصل", 14, TXT, true); call.setGravity(Gravity.CENTER); call.setPadding(dp(10), dp(10), dp(10), dp(10)); call.setBackground(bg(Color.parseColor("#4A2060"), 12));
                call.setOnClickListener(v -> { try { startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + o.optString("t")))); } catch (Exception e) {} }); r.addView(call, p); }
            c.addView(r, lp(10)); c.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف " + o.optString("n") + "؟").setPositiveButton("حذف", (d, w) -> { ppl.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(10));
        }
        TextView add = tv("＋ شخص جديد", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(16), dp(14), dp(16), dp(14)); add.setBackground(bg(PK, 18)); add.setOnClickListener(v -> add()); body.addView(add, lp(14));
        body.addView(tv("ضغطة طويلة على الكارت للحذف. الأسماء والأرقام محفوظة على جهازك فقط.", 12, SUB, false), lp(8));
    }
    int idx(JSONObject o) { for (int i = 0; i < ppl.length(); i++) if (ppl.optJSONObject(i) == o) return i; return -1; }

    void add() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = new EditText(this); n.setHint("الاسم (مثال: خالتي)"); n.setSingleLine(true); final EditText t = new EditText(this); t.setHint("رقم الهاتف (اختياري)"); t.setInputType(InputType.TYPE_CLASS_PHONE); t.setSingleLine(true);
        final RadioGroup rg = new RadioGroup(this); for (int i = 0; i < FN.length; i++) { RadioButton rb = new RadioButton(this); rb.setText(FN[i]); rb.setId(400 + i); rg.addView(rb); } rg.check(402);
        f.addView(n); f.addView(t); f.addView(rg); ScrollView sv = new ScrollView(this); sv.addView(f);
        new AlertDialog.Builder(this).setTitle("شخص جديد").setView(sv).setPositiveButton("حفظ", (d, w) -> { if (n.getText().toString().trim().isEmpty()) return;
            try { JSONObject o = new JSONObject(); o.put("n", n.getText().toString().trim()); o.put("t", t.getText().toString().trim()); o.put("f", rg.getCheckedRadioButtonId() - 400); o.put("l", today()); ppl.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
