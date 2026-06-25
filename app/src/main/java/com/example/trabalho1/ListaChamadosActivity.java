package com.example.trabalho1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.trabalho1.databinding.ActivityListaChamadosBinding;

import java.util.ArrayList;
import java.util.List;

public class ListaChamadosActivity extends AppCompatActivity {

    private ActivityListaChamadosBinding binding;
    private ChamadoAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityListaChamadosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = AppDatabase.getInstance(this);
        binding.rvChamados.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ChamadoAdapter(chamado -> {
            Intent intent = new Intent(ListaChamadosActivity.this, AtendimentoActivity.class);
            intent.putExtra("CHAMADO_ID", chamado.getId());
            startActivity(intent);
        });
        binding.rvChamados.setAdapter(adapter);

        binding.btnFiltroTodos.setOnClickListener(v -> carregarChamados(StatusConstants.FILTRO_TODOS));
        binding.btnFiltroAberto.setOnClickListener(v -> carregarChamados(StatusConstants.ABERTO));
        binding.btnFiltroAndamento.setOnClickListener(v -> carregarChamados(StatusConstants.EM_ANDAMENTO));
        binding.btnFiltroConcluido.setOnClickListener(v -> carregarChamados(StatusConstants.CONCLUIDO));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarChamados(StatusConstants.FILTRO_TODOS);
    }

    private void carregarChamados(String filtro) {
        new Thread(() -> {
            List<Chamado> chamados;
            if (StatusConstants.FILTRO_TODOS.equals(filtro)) {
                chamados = db.chamadoDao().getAll();
            } else {
                chamados = db.chamadoDao().getByStatus(filtro);
            }

            final List<Chamado> chamadosFinal = chamados;
            final String filtroFinal = filtro;
            runOnUiThread(() -> {
                if (chamadosFinal.isEmpty()) {
                    binding.rvChamados.setVisibility(View.GONE);
                    binding.tvEmptyState.setVisibility(View.VISIBLE);
                    String statusText = StatusConstants.FILTRO_TODOS.equals(filtroFinal) ? "" :
                            "em status '" + filtroFinal + "' ";
                    binding.tvEmptyState.setText("Nenhum chamado " + statusText + "encontrado.");
                } else {
                    binding.rvChamados.setVisibility(View.VISIBLE);
                    binding.tvEmptyState.setVisibility(View.GONE);
                    adapter.submitList(chamadosFinal);
                }
            });
        }).start();
    }
}
