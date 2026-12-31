package com.apkcim.tazminat;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkcim.uikit.Ui;

/**
 * Kıdem ve İhbar Tazminatı — giydirilmiş brüt ücret, kıdem (30 gün/yıl) ve ihbar süreleri
 * (2/4/6/8 hafta), isteğe bağlı kıdem tavanı. APKCIM, com.apkcim.tazminat.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFFD62839, C2 = 0xFFF0544F;
    private static final int DARK = 0xFF102A33, GOLD = 0xFFFFC857;

    private Ui ui;
    private EditText brut, yil, ay, tavan;
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKCIM · İş hukuku", "Kıdem ve İhbar Tazminatı",
                "Giydirilmiş brüt ücretinizi ve çalışma sürenizi girin; kıdem tazminatı, ihbar tazminatı ve toplamı hesaplansın.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        form.addView(ui.tv("Giydirilmiş aylık brüt ücret (TL)", 13, ui.muted, false));
        brut = (EditText) ui.input("Brüt maaş + yol + yemek (ör. 42.000)", false);
        form.addView(brut, ui.match(6));

        LinearLayout row = ui.row();
        LinearLayout c1 = ui.col(), c2 = ui.col();
        c1.addView(ui.tv("Çalışma süresi — yıl", 13, ui.muted, false));
        yil = (EditText) ui.input("Ör: 3", false);
        c1.addView(yil, ui.match(6));
        c2.addView(ui.tv("+ ay", 13, ui.muted, false));
        ay = (EditText) ui.input("0–11", false);
        c2.addView(ay, ui.match(6));
        LinearLayout.LayoutParams l1 = ui.weight(1f), l2 = ui.weight(1f);
        l1.rightMargin = ui.dp(8);
        row.addView(c1, l1); row.addView(c2, l2);
        form.addView(row, ui.match(12));

        form.addView(ui.tv("Kıdem tazminatı tavanı — aylık brüt (TL, isteğe bağlı)", 13, ui.muted, false), ui.match(12));
        tavan = (EditText) ui.input("Boş bırakırsan tavan uygulanmaz", false);
        form.addView(tavan, ui.match(6));
        body.addView(form);

        TextView calc = ui.button("Tazminatı hesapla", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("Kurallar nereden geliyor?", 16, ui.ink, true));
        rules.addView(ui.kv("Kıdem tazminatı", "Her tam yıl için 30 günlük brüt ücret", ui.ink, true));
        rules.addView(ui.kv("İhbar süresi", "2 / 4 / 6 / 8 hafta", ui.ink, true));
        rules.addView(ui.tv("Kıdem: 1475 sayılı Kanun md. 14 uyarınca her tam yıl için 30 günlük giydirilmiş brüt ücret ödenir; artan aylar oranla hesaplanır. İhbar: 4857 sayılı İş Kanunu md. 17'deki süreler — 6 aydan az çalışanda 2 hafta, 6 ay–1,5 yıl arasında 4 hafta, 1,5–3 yıl arasında 6 hafta, 3 yıldan fazlada 8 hafta. Kıdem tazminatında yasal tavan vardır; tavan her dönem memur maaş katsayısına göre güncellenir. Bu hesaplayıcı gelir vergisi ve damga vergisi kesintisini, ayrıca yıllık izin ve fazla mesai alacaklarını içermez; sonuç bilgilendirme amaçlıdır.", 12.5f, ui.muted, false), ui.match(10));
        body.addView(rules);

        TextView foot = ui.tv("APKCIM tarafından yapıldı · çevrimdışı · reklamsız · resmî işlemler için İK uzmanınıza veya bir avukata danışın.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, 0xFFB9CBD0, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(android.view.Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private void calc() {
        out.removeAllViews();
        double b = Ui.parse(brut.getText().toString());
        String ys = yil.getText().toString().trim(), as = ay.getText().toString().trim(), ts = tavan.getText().toString().trim();
        double y = ys.length() == 0 ? 0 : Ui.parse(ys);
        double m = as.length() == 0 ? 0 : Ui.parse(as);
        double cap = ts.length() == 0 ? 0 : Ui.parse(ts);
        if (Double.isNaN(b) || b <= 0 || b > 1e10) { ui.toast("Geçerli bir brüt ücret girin"); return; }
        if (Double.isNaN(y) || y < 0 || y > 60) { ui.toast("Yıl 0 ile 60 arasında olmalı"); return; }
        if (Double.isNaN(m) || m < 0 || m >= 12) { ui.toast("Ay 0 ile 11 arasında olmalı"); return; }
        if (Double.isNaN(cap) || cap < 0) { ui.toast("Tavan boş ya da pozitif bir tutar olmalı"); return; }
        double months = y * 12 + m;
        if (months <= 0) { ui.toast("Çalışma süresi en az 1 ay olmalı"); return; }
        double base = cap > 0 ? Math.min(b, cap) : b;
        double kidem = base * months / 12.0;
        int hafta = months < 6 ? 2 : (months < 18 ? 4 : (months < 36 ? 6 : 8));
        double ihbar = b * (hafta * 7) / 30.0;
        double total = kidem + ihbar;

        LinearLayout panel = ui.panel(DARK, 26, 18);
        panel.setLayoutParams(ui.match(16));
        panel.addView(ui.tv("TOPLAM KIDEM + İHBAR", 11.5f, 0xFFB9CBD0, true));
        panel.addView(ui.tv(Ui.money(total), 32, GOLD, true));
        panel.addView(ui.divider());
        kv(panel, "Kıdem tazminatı (" + Ui.num(months, months == Math.rint(months) ? 0 : 1) + " ay)", Ui.money(kidem), 0xFFFFFFFF, true);
        kv(panel, "İhbar tazminatı (" + hafta + " hafta = " + (hafta * 7) + " gün)", Ui.money(ihbar), 0xFFFFFFFF, true);
        kv(panel, "Toplam", Ui.money(total), GOLD, true);
        out.addView(panel);

        LinearLayout tc = ui.card();
        tc.addView(ui.tv("Hesap dökümü", 15.5f, ui.ink, true));
        tc.addView(ui.kv("Esas alınan aylık brüt ücret", Ui.money(base), ui.ink, true));
        tc.addView(ui.kv("Kıdemde tavan", cap > 0 ? (b > cap ? "Uygulandı (tavan " + Ui.money(cap) + ")" : "Girildi ama aşılmıyor") : "Uygulanmadı", ui.ink, false));
        tc.addView(ui.kv("İhbar süresi", hafta + " hafta (" + (hafta * 7) + " gün)", ui.ink, false));
        tc.addView(ui.kv("Brüt kıdem", Ui.money(kidem), ui.ink, false));
        tc.addView(ui.kv("Brüt ihbar", Ui.money(ihbar), ui.ink, false));
        tc.addView(ui.tv("Kesintiler (gelir vergisi, damga vergisi) bu tutarın üzerinden ayrıca hesaplanır; kıdem tazminatı gelir vergisinden istisna olmakla birlikte damga vergisine tabidir.", 12, ui.muted, false), ui.match(8));
        out.addView(tc);
        out.requestFocus();
    }
}
