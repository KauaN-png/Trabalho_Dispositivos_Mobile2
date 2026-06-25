package com.example.trabalho1;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalho1.databinding.ActivityEstatisticasBinding;

public class EstatisticasActivity extends AppCompatActivity {

    private ActivityEstatisticasBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEstatisticasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        carregarEstatisticas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarEstatisticas();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void carregarEstatisticas() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            int total = db.chamadoDao().getTotalCount();
            int abertos = db.chamadoDao().getCountByStatus(StatusConstants.ABERTO);
            int andamento = db.chamadoDao().getCountByStatus(StatusConstants.EM_ANDAMENTO);
            int concluidos = db.chamadoDao().getCountByStatus(StatusConstants.CONCLUIDO);

            runOnUiThread(() -> {
                binding.tvValorTotal.setText(String.valueOf(total));
                binding.tvValorAbertos.setText(String.valueOf(abertos));
                binding.tvValorAndamento.setText(String.valueOf(andamento));
                binding.tvValorConcluidos.setText(String.valueOf(concluidos));
            });
        }).start();
    }
}
