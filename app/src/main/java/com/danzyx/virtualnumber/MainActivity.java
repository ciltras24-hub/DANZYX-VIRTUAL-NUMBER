package com.danzyx.virtualnumber;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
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

    private final String API = "https://danzyx-wallet.ciltras24.workers.dev";
    private final int bg = Color.rgb(8,14,26);
    private final int blue = Color.rgb(8,124,240);
    private final int white = Color.WHITE;
    private final int cyan = Color.rgb(0,213,255);

    private int nominal = 5000;
    private String token = "";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("danzyx_session", MODE_PRIVATE);
        token = prefs.getString("token", "");
        showDashboard();
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(white);
        t.setTextSize(size);
        t.setPadding(0,8,0,8);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(white);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(blue));
        return b;
    }

    private LinearLayout layout() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(25,30,25,30);
        l.setBackgroundColor(bg);
        return l;
    }

    private void showDashboard() {
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnDeposit).setOnClickListener(v -> showDeposit());
        findViewById(R.id.btnNomor).setOnClickListener(v -> showPage("BELI NOMOR VIRTUAL"));
        findViewById(R.id.btnRiwayat).setOnClickListener(v -> showPage("RIWAYAT TRANSAKSI"));
        findViewById(R.id.btnRefund).setOnClickListener(v -> showPage("PENGAJUAN REFUND"));

        View content = ((android.view.ViewGroup)findViewById(android.R.id.content)).getChildAt(0);
        if (content instanceof ScrollView) {
            LinearLayout root = (LinearLayout)((ScrollView)content).getChildAt(0);
            Button admin = button("LOGIN ADMIN");
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,55);
            p.topMargin = 12;
            root.addView(admin, Math.max(0,root.getChildCount()-1), p);
            admin.setOnClickListener(v -> showAdminLogin());
        }
    }

    private void showDeposit() {
        LinearLayout l = layout();
        l.addView(text("DEPOSIT SALDO",25));
        l.addView(text("Pilih nominal deposit kamu",16));

        String[] pilihan = new String[35];
        for (int i=0;i<35;i++) {
            pilihan[i] = "Rp " + String.format("%,d",(i+1)*1000).replace(',', '.');
        }

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item, pilihan);
        spinner.setAdapter(adapter);
        spinner.setSelection(4);
        l.addView(spinner);

        EditText custom = new EditText(this);
        custom.setHint("Atau masukkan nominal Rp1.000–Rp35.000");
        custom.setHintTextColor(Color.GRAY);
        custom.setTextColor(white);
        custom.setInputType(2);
        l.addView(custom);

        Button lanjut = button("LANJUTKAN");
        Button kembali = button("KEMBALI");
        l.addView(lanjut);
        l.addView(kembali);

        lanjut.setOnClickListener(v -> {
            String value = custom.getText().toString().trim();
            if (!value.isEmpty()) {
                try {
                    nominal = Integer.parseInt(value);
                } catch (Exception e) {
                    Toast.makeText(this,"Nominal tidak valid",Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                nominal = (spinner.getSelectedItemPosition()+1)*1000;
            }

            if (nominal < 1000 || nominal > 35000) {
                Toast.makeText(this,"Nominal harus Rp1.000 sampai Rp35.000",Toast.LENGTH_LONG).show();
                return;
            }
            showPayment();
        });

        kembali.setOnClickListener(v -> showDashboard());
        setContentView(l);
    }

    private void showPayment() {
        LinearLayout l = layout();
        l.addView(text("PEMBAYARAN QRIS",24));
        l.addView(text("Nominal deposit kamu",16));

        TextView amount = text(
            "Rp " + String.format("%,d",nominal).replace(',', '.'),
            30);
        amount.setTextColor(cyan);
        amount.setTypeface(null,Typeface.BOLD);
        l.addView(amount);

        ImageView image = new ImageView(this);
        image.setImageResource(R.drawable.qris_danzyx);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        l.addView(image,new LinearLayout.LayoutParams(-1,320));

        l.addView(text("Scan QRIS dan masukkan nominal pembayaran yang tertera.",15));
        l.addView(text("Pembayaran akan diverifikasi sebelum saldo ditambahkan.",14));

        Button back = button("KEMBALI PILIH NOMINAL");
        l.addView(back);
        back.setOnClickListener(v -> showDeposit());
        setContentView(l);
    }

    private void showPage(String title) {
        LinearLayout l = layout();
        l.addView(text(title,24));
        Button back = button("KEMBALI");
        l.addView(back);
        back.setOnClickListener(v -> showDashboard());
        setContentView(l);
    }

    private void showAdminLogin() {
        LinearLayout l = layout();
        l.addView(text("DANZYX ADMIN LOGIN",25));
        l.addView(text("Masuk menggunakan akun administrator",14));

        EditText email = new EditText(this);
        email.setHint("Email admin");
        email.setTextColor(white);
        email.setHintTextColor(Color.GRAY);
        email.setInputType(33);
        l.addView(email);

        EditText password = new EditText(this);
        password.setHint("Password");
        password.setTextColor(white);
        password.setHintTextColor(Color.GRAY);
        password.setInputType(129);
        l.addView(password);

        TextView status = text("",14);
        l.addView(status);

        Button masuk = button("MASUK ADMIN");
        Button kembali = button("KEMBALI");
        l.addView(masuk);
        l.addView(kembali);

        masuk.setOnClickListener(v -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                status.setText("Email dan password wajib diisi");
                return;
            }

            masuk.setEnabled(false);
            status.setText("Menghubungkan ke server...");

            executor.execute(() -> {
                JSONObject body = new JSONObject();
                try {
                    body.put("email",e);
                    body.put("password",p);
                    JSONObject result = request("/api/login","POST",body.toString(),null);
                    handler.post(() -> {
                        masuk.setEnabled(true);
                        if (result.optBoolean("success")) {
                            JSONObject user = result.optJSONObject("user");
                            String role = user == null ? "" : user.optString("role");
                            if (!"admin".equals(role)) {
                                status.setText("Akun ini bukan administrator.");
                                return;
                            }

                            token = result.optString("token");
                            prefs.edit().putString("token",token).apply();
                            showAdminDashboard();
                        } else {
                            status.setText(result.optString("message","Login gagal"));
                        }
                    });
                } catch (Exception ex) {
                    handler.post(() -> {
                        masuk.setEnabled(true);
                        status.setText("Gagal terhubung: " + ex.getMessage());
                    });
                }
            });
        });

        kembali.setOnClickListener(v -> showDashboard());
        setContentView(l);
    }

    private JSONObject request(String path, String method, String data, String auth)
        throws Exception {

        HttpURLConnection c = (HttpURLConnection)new URL(API+path).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("Content-Type","application/json");

        if (auth != null && !auth.isEmpty()) {
            c.setRequestProperty("Authorization","Bearer "+auth);
        }

        if (data != null) {
            c.setDoOutput(true);
            try (OutputStream os = c.getOutputStream()) {
                os.write(data.getBytes("UTF-8"));
            }
        }

        int code = c.getResponseCode();
        java.io.InputStream stream =
            (code >= 200 && code < 400) ? c.getInputStream() : c.getErrorStream();

        BufferedReader reader = new BufferedReader(new InputStreamReader(stream,"UTF-8"));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line=reader.readLine())!=null) result.append(line);
        reader.close();
        c.disconnect();
        return new JSONObject(result.toString());
    }

    private void showAdminDashboard() {
        LinearLayout l = layout();
        l.addView(text("DASHBOARD ADMIN",25));
        l.addView(text("Deposit masuk yang menunggu verifikasi",14));

        TextView status = text("Memuat data...",14);
        l.addView(status);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        l.addView(list);

        Button refresh = button("MUAT ULANG DEPOSIT");
        Button logout = button("LOGOUT ADMIN");
        l.addView(refresh);
        l.addView(logout);

        refresh.setOnClickListener(v -> loadDeposits(status,list,refresh));
        logout.setOnClickListener(v -> {
            String oldToken = token;
            token = "";
            prefs.edit().remove("token").apply();
            executor.execute(() -> {
                try {
                    request("/api/logout","POST","{}",oldToken);
                } catch (Exception ignored) {}
            });
            showDashboard();
        });

        setContentView(l);
        loadDeposits(status,list,refresh);
    }

    private void loadDeposits(TextView status, LinearLayout list, Button refresh) {
        refresh.setEnabled(false);
        status.setText("Mengambil daftar deposit...");
        list.removeAllViews();

        executor.execute(() -> {
            try {
                JSONObject result = request("/api/admin/deposits","GET",null,token);
                handler.post(() -> {
                    refresh.setEnabled(true);
                    if (!result.optBoolean("success")) {
                        status.setText(result.optString("message","Gagal mengambil deposit"));
                        if ("Sesi tidak valid".equals(result.optString("message"))) {
                            token = "";
                            prefs.edit().remove("token").apply();
                        }
                        return;
                    }

                    JSONArray deposits = result.optJSONArray("deposits");
                    int count = deposits == null ? 0 : deposits.length();
                    status.setText("Deposit menunggu: " + count);

                    if (count == 0) {
                        list.addView(text("Belum ada deposit pending.",15));
                        return;
                    }

                    for (int i=0;i<count;i++) {
                        JSONObject d = deposits.optJSONObject(i);
                        if (d == null) continue;

                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(15,15,15,15);
                        card.setBackgroundColor(Color.rgb(20,36,58));

                        card.addView(text("Deposit #" + d.optInt("id"),18));
                        card.addView(text("Nama: " + d.optString("name"),14));
                        card.addView(text("Email: " + d.optString("email"),14));
                        card.addView(text("Nominal: Rp " +
                            String.format("%,d",d.optLong("amount")).replace(',', '.'),17));
                        card.addView(text("Metode: " + d.optString("method"),14));
                        card.addView(text("Referensi: " + d.optString("reference"),12));
                        card.addView(text("Status: " + d.optString("status"),14));

                        LinearLayout.LayoutParams cp =
                            new LinearLayout.LayoutParams(-1,-2);
                        cp.setMargins(0,10,0,10);
                        list.addView(card,cp);
                    }
                });
            } catch (Exception ex) {
                handler.post(() -> {
                    refresh.setEnabled(true);
                    status.setText("Koneksi gagal: " + ex.getMessage());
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
