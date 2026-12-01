
package com.danzyx.virtualnumber;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.content.SharedPreferences;
import android.widget.*;
import android.text.InputType;

import org.json.JSONObject;
import org.json.JSONArray;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private final String API =
        "https://danzyx-wallet.ciltras24.workers.dev";

    private final int BG = Color.rgb(8,14,26);
    private final int CARD = Color.rgb(20,36,58);
    private final int BLUE = Color.rgb(8,124,240);
    private final int CYAN = Color.rgb(0,213,255);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(160,175,195);

    private int nominal = 5000;
    private String token = "";

    private final ExecutorService executor =
        Executors.newSingleThreadExecutor();

    private final Handler handler =
        new Handler(Looper.getMainLooper());

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("danzyx_session", MODE_PRIVATE);
        token = prefs.getString("token", "");

        showDashboard();
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable gradient(int radius) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{BLUE, Color.rgb(0,85,180)}
        );
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(WHITE);
        t.setTextSize(size);
        t.setPadding(0,dp(5),0,dp(5));
        return t;
    }

    private TextView heading(String value) {
        TextView t = text(value,25);
        t.setTypeface(null,Typeface.BOLD);
        return t;
    }

    private TextView button(String value) {
        TextView b = new TextView(this);
        b.setText(value);
        b.setTextColor(WHITE);
        b.setTextSize(15);
        b.setTypeface(null,Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16),dp(14),dp(16),dp(14));
        b.setMinHeight(dp(56));
        b.setBackground(gradient(16));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    private TextView secondaryButton(String value) {
        TextView b = button(value);
        b.setBackground(shape(Color.rgb(20,47,77),16));
        return b;
    }

    private LinearLayout layout() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(22),dp(28),dp(22),dp(25));
        l.setBackgroundColor(BG);
        return l;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(20),dp(18),dp(20),dp(18));
        c.setBackground(shape(CARD,20));
        return c;
    }

    private void addSpace(LinearLayout l, int height) {
        View v = new View(this);
        l.addView(v,new LinearLayout.LayoutParams(1,dp(height)));
    }

    private void addButton(LinearLayout l, TextView b,
                          Runnable action, int top) {
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(58));
        p.topMargin = dp(top);
        l.addView(b,p);
        b.setOnClickListener(v -> action.run());
    }

    private void setPage(LinearLayout content) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        scroll.setClipToPadding(false);
        scroll.addView(content);
        setContentView(scroll);
    }

    private void styleDashboardButton(View view, int color) {
        if (view instanceof TextView) {
            TextView b = (TextView)view;
            b.setBackground(shape(color,16));
            b.setTextColor(WHITE);
            b.setTextSize(15);
            b.setTypeface(null,Typeface.BOLD);
            b.setGravity(Gravity.CENTER);
            b.setAllCaps(false);
            b.setMinHeight(dp(60));
            b.setPadding(dp(12),dp(12),dp(12),dp(12));
            b.setStateListAnimator(null);
        }
    }

    private void showDashboard() {
        setContentView(R.layout.activity_main);

        View deposit = findViewById(R.id.btnDeposit);
        View nomor = findViewById(R.id.btnNomor);
        View riwayat = findViewById(R.id.btnRiwayat);
        View refund = findViewById(R.id.btnRefund);

        styleDashboardButton(deposit,BLUE);
        styleDashboardButton(nomor,Color.rgb(20,47,77));
        styleDashboardButton(riwayat,Color.rgb(20,47,77));
        styleDashboardButton(refund,Color.rgb(20,47,77));

        deposit.setOnClickListener(v -> showDeposit());
        nomor.setOnClickListener(v -> showPage("BELI NOMOR VIRTUAL"));
        riwayat.setOnClickListener(v -> showPage("RIWAYAT TRANSAKSI"));
        refund.setOnClickListener(v -> showPage("PENGAJUAN REFUND"));

        View content =
            ((ViewGroup)findViewById(android.R.id.content)).getChildAt(0);

        if (content instanceof ScrollView) {
            LinearLayout root =
                (LinearLayout)((ScrollView)content).getChildAt(0);

            TextView admin = secondaryButton("♙   LOGIN ADMIN");

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1,dp(58));

            p.topMargin = dp(13);

            root.addView(admin,Math.max(0,root.getChildCount()-1),p);

            admin.setOnClickListener(v -> showAdminLogin());
        }
    }

    private EditText edit(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(Color.rgb(120,140,165));
        e.setTextColor(WHITE);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setPadding(dp(16),dp(13),dp(16),dp(13));
        e.setBackground(shape(Color.rgb(25,42,64),13));
        return e;
    }

    private void showDeposit() {
        LinearLayout l = layout();

        l.addView(heading("DEPOSIT SALDO"));
        l.addView(text("Isi saldo akun DANZYX kamu",14));

        addSpace(l,22);

        LinearLayout c = card();
        c.addView(text("PILIH NOMINAL",13));

        String[] pilihan = new String[35];

        for (int i=0;i<35;i++) {
            pilihan[i] = "Rp " +
                String.format("%,d",(i+1)*1000).replace(',','.');
        }

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            pilihan
        );

        spinner.setAdapter(adapter);
        spinner.setSelection(4);

        c.addView(spinner);

        addSpace(c,15);
        c.addView(text("ATAU MASUKKAN NOMINAL SENDIRI",12));

        EditText custom = edit(
            "Contoh: 15000",
            InputType.TYPE_CLASS_NUMBER
        );

        c.addView(custom);
        l.addView(c);

        addSpace(l,20);

        TextView lanjut = button("LANJUTKAN PEMBAYARAN");
        TextView kembali = secondaryButton("KEMBALI");

        addButton(l,lanjut,() -> {
            String value = custom.getText().toString().trim();

            if (!value.isEmpty()) {
                try {
                    nominal = Integer.parseInt(value);
                } catch (Exception e) {
                    Toast.makeText(this,
                        "Nominal tidak valid",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                nominal =
                    (spinner.getSelectedItemPosition()+1)*1000;
            }

            if (nominal < 1000 || nominal > 35000) {
                Toast.makeText(this,
                    "Nominal harus Rp1.000 sampai Rp35.000",
                    Toast.LENGTH_LONG).show();
                return;
            }

            showPayment();
        },0);

        addButton(l,kembali,() -> showDashboard(),12);

        setPage(l);
    }

    private void showPayment() {
        LinearLayout l = layout();

        l.addView(heading("PEMBAYARAN"));
        l.addView(text("Selesaikan deposit melalui QRIS",14));

        addSpace(l,22);

        LinearLayout c = card();

        c.addView(text("TOTAL PEMBAYARAN",13));

        TextView amount = text(
            "Rp " + String.format("%,d",nominal).replace(',','.'),
            32
        );

        amount.setTextColor(CYAN);
        amount.setTypeface(null,Typeface.BOLD);

        c.addView(amount);
        l.addView(c);

        addSpace(l,20);

        LinearLayout qrCard = card();
        qrCard.setGravity(Gravity.CENTER);

        TextView qrTitle = text("SCAN QRIS",15);
        qrTitle.setTypeface(null,Typeface.BOLD);
        qrCard.addView(qrTitle);

        ImageView image = new ImageView(this);
        image.setImageResource(R.drawable.qris_danzyx);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);

        qrCard.addView(image,
            new LinearLayout.LayoutParams(-1,dp(300)));

        l.addView(qrCard);

        addSpace(l,15);

        l.addView(text(
            "Scan QRIS dan masukkan nominal pembayaran yang tertera.",
            14
        ));

        l.addView(text(
            "Pembayaran akan diverifikasi sebelum saldo ditambahkan.",
            13
        ));

        addSpace(l,15);

        TextView back = secondaryButton("KEMBALI PILIH NOMINAL");
        addButton(l,back,() -> showDeposit(),0);

        setPage(l);
    }

    private void showPage(String title) {
        LinearLayout l = layout();

        l.addView(heading(title));
        addSpace(l,15);

        LinearLayout c = card();
        c.addView(text("Fitur ini belum diaktifkan.",15));
        c.addView(text(
            "Halaman ini membutuhkan pengembangan API dan sistem transaksi.",
            13
        ));

        l.addView(c);

        addSpace(l,20);

        TextView back = secondaryButton("KEMBALI KE DASHBOARD");
        addButton(l,back,() -> showDashboard(),0);

        setPage(l);
    }

    private void showAdminLogin() {
        LinearLayout l = layout();

        l.addView(heading("DANZYX ADMIN"));
        l.addView(text("Masuk ke panel administrator",14));

        addSpace(l,25);

        LinearLayout c = card();

        c.addView(text("EMAIL ADMIN",12));
        EditText email = edit(
            "Masukkan email admin",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        c.addView(email);

        addSpace(c,15);

        c.addView(text("PASSWORD",12));

        EditText password = edit(
            "Masukkan password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        c.addView(password);

        l.addView(c);

        addSpace(l,15);

        TextView status = text("",13);
        l.addView(status);

        TextView masuk = button("MASUK ADMIN");
        TextView kembali = secondaryButton("KEMBALI");

        addButton(l,masuk,() -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                status.setText("Email dan password wajib diisi");
                return;
            }

            masuk.setEnabled(false);
            status.setText("Menghubungkan ke server...");

            executor.execute(() -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("email",e);
                    body.put("password",p);

                    JSONObject result = request(
                        "/api/login",
                        "POST",
                        body.toString(),
                        null
                    );

                    handler.post(() -> {
                        masuk.setEnabled(true);

                        if (result.optBoolean("success")) {
                            JSONObject user = result.optJSONObject("user");

                            String role = user == null
                                ? ""
                                : user.optString("role");

                            if (!"admin".equals(role)) {
                                status.setText(
                                    "Akun ini bukan administrator."
                                );
                                return;
                            }

                            token = result.optString("token");
                            prefs.edit().putString("token",token).apply();

                            showAdminDashboard();

                        } else {
                            status.setText(
                                result.optString("message","Login gagal")
                            );
                        }
                    });

                } catch (Exception ex) {
                    handler.post(() -> {
                        masuk.setEnabled(true);
                        status.setText(
                            "Gagal terhubung: " + ex.getMessage()
                        );
                    });
                }
            });

        },0);

        addButton(l,kembali,() -> showDashboard(),12);

        setPage(l);
    }

    private JSONObject request(
        String path,
        String method,
        String data,
        String auth
    ) throws Exception {

        HttpURLConnection c =
            (HttpURLConnection)new URL(API+path).openConnection();

        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("Content-Type","application/json");

        if (auth != null && !auth.isEmpty()) {
            c.setRequestProperty(
                "Authorization",
                "Bearer "+auth
            );
        }

        if (data != null) {
            c.setDoOutput(true);

            try (OutputStream os = c.getOutputStream()) {
                os.write(data.getBytes("UTF-8"));
            }
        }

        int code = c.getResponseCode();

        java.io.InputStream stream =
            (code >= 200 && code < 400)
            ? c.getInputStream()
            : c.getErrorStream();

        BufferedReader reader =
            new BufferedReader(
                new InputStreamReader(stream,"UTF-8")
            );

        StringBuilder result = new StringBuilder();
        String line;

        while ((line=reader.readLine())!=null) {
            result.append(line);
        }

        reader.close();
        c.disconnect();

        return new JSONObject(result.toString());
    }

    private void showAdminDashboard() {
        LinearLayout l = layout();

        l.addView(heading("ADMIN DASHBOARD"));
        l.addView(text("Manajemen deposit DANZYX",14));

        addSpace(l,20);

        LinearLayout summary = card();
        summary.addView(text("DEPOSIT MENUNGGU VERIFIKASI",12));

        TextView status = text("Memuat data...",23);
        status.setTextColor(CYAN);
        status.setTypeface(null,Typeface.BOLD);

        summary.addView(status);
        l.addView(summary);

        addSpace(l,15);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        l.addView(list);

        TextView refresh = button("MUAT ULANG DEPOSIT");
        TextView logout = secondaryButton("LOGOUT ADMIN");

        addButton(l,refresh,
            () -> loadDeposits(status,list,refresh),0);

        addButton(l,logout,() -> {
            String oldToken = token;

            token = "";
            prefs.edit().remove("token").apply();

            executor.execute(() -> {
                try {
                    request("/api/logout","POST","{}",oldToken);
                } catch (Exception ignored) {}
            });

            showDashboard();
        },12);

        setPage(l);

        loadDeposits(status,list,refresh);
    }

    private void loadDeposits(
        TextView status,
        LinearLayout list,
        TextView refresh
    ) {
        refresh.setEnabled(false);
        status.setText("Mengambil daftar deposit...");
        list.removeAllViews();

        executor.execute(() -> {
            try {
                JSONObject result = request(
                    "/api/admin/deposits",
                    "GET",
                    null,
                    token
                );

                handler.post(() -> {
                    refresh.setEnabled(true);

                    if (!result.optBoolean("success")) {
                        status.setText(
                            result.optString(
                                "message",
                                "Gagal mengambil deposit"
                            )
                        );

                        if ("Sesi tidak valid".equals(
                            result.optString("message")
                        )) {
                            token = "";
                            prefs.edit().remove("token").apply();
                        }

                        return;
                    }

                    JSONArray deposits =
                        result.optJSONArray("deposits");

                    int count = deposits == null
                        ? 0
                        : deposits.length();

                    status.setText(" " + count + " deposit");

                    if (count == 0) {
                        LinearLayout empty = card();
                        empty.addView(text(
                            "Belum ada deposit pending.",
                            14
                        ));
                        list.addView(empty);
                        return;
                    }

                    for (int i=0;i<count;i++) {
                        JSONObject d = deposits.optJSONObject(i);

                        if (d == null) continue;

                        LinearLayout item = card();

                        TextView title = text(
                            "DEPOSIT #" + d.optInt("id"),
                            18
                        );

                        title.setTypeface(null,Typeface.BOLD);
                        title.setTextColor(CYAN);

                        item.addView(title);

                        item.addView(text(
                            "Nama: " + d.optString("name"),14
                        ));

                        item.addView(text(
                            "Email: " + d.optString("email"),14
                        ));

                        item.addView(text(
                            "Nominal: Rp " +
                            String.format(
                                "%,d",
                                d.optLong("amount")
                            ).replace(',','.'),
                            17
                        ));

                        item.addView(text(
                            "Metode: " + d.optString("method"),14
                        ));

                        item.addView(text(
                            "Referensi: " +
                            d.optString("reference"),12
                        ));

                        item.addView(text(
                            "Status: " + d.optString("status"),14
                        ));

                        LinearLayout.LayoutParams p =
                            new LinearLayout.LayoutParams(-1,-2);

                        p.bottomMargin = dp(13);

                        list.addView(item,p);
                    }
                });

            } catch (Exception ex) {
                handler.post(() -> {
                    refresh.setEnabled(true);
                    status.setText(
                        "Koneksi gagal: " + ex.getMessage()
                    );
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
