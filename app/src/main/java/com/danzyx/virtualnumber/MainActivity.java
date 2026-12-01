
package com.danzyx.virtualnumber;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button deposit = findViewById(R.id.btnDeposit);
        Button nomor = findViewById(R.id.btnNomor);
        Button riwayat = findViewById(R.id.btnRiwayat);
        Button refund = findViewById(R.id.btnRefund);

        deposit.setOnClickListener(v ->
            Toast.makeText(this, "Menu Deposit", Toast.LENGTH_SHORT).show());

        nomor.setOnClickListener(v ->
            Toast.makeText(this, "Menu Beli Nomor", Toast.LENGTH_SHORT).show());

        riwayat.setOnClickListener(v ->
            Toast.makeText(this, "Menu Riwayat", Toast.LENGTH_SHORT).show());

        refund.setOnClickListener(v ->
            Toast.makeText(this, "Menu Refund", Toast.LENGTH_SHORT).show());
    }
}
