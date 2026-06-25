package com.example.trabalho1;

import android.app.AlertDialog;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalho1.databinding.ActivityAtendimentoBinding;

import java.io.File;

public class AtendimentoActivity extends AppCompatActivity {

    private ActivityAtendimentoBinding binding;
    private AppDatabase db;
    private Chamado chamado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAtendimentoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Atendimento");
        }

        db = AppDatabase.getInstance(this);

        // Usar o mesmo recurso de array que o CadastroChamadoActivity
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spStatus.setAdapter(adapter);

        int chamadoId = getIntent().getIntExtra("CHAMADO_ID", -1);
        if (chamadoId != -1) {
            carregarChamado(chamadoId);
        }

        binding.btnAtualizar.setOnClickListener(v -> atualizarAtendimento());
        binding.btnExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void carregarChamado(int id) {
        new Thread(() -> {
            chamado = db.chamadoDao().getById(id);
            runOnUiThread(() -> {
                if (chamado != null) {
                    binding.tvDetalheTitulo.setText(chamado.getTitulo());
                    binding.tvDetalheData.setText("Data: " + chamado.getDataCadastro());
                    binding.tvDetalheLocal.setText("Local: " + chamado.getLocal());
                    binding.tvDetalheDescricao.setText(chamado.getDescricao());
                    binding.etSolucao.setText(chamado.getSolucao());

                    // Carregar foto se existir
                    String imagePath = chamado.getImagePath();
                    if (imagePath != null && !imagePath.isEmpty()) {
                        File imgFile = new File(imagePath);
                        if (imgFile.exists()) {
                            binding.ivDetalheFoto.setImageBitmap(BitmapFactory.decodeFile(imagePath));
                            binding.ivDetalheFoto.setVisibility(android.view.View.VISIBLE);
                        } else {
                            binding.ivDetalheFoto.setVisibility(android.view.View.GONE);
                        }
                    } else {
                        binding.ivDetalheFoto.setVisibility(android.view.View.GONE);
                    }

                    // Selecionar status atual no spinner
                    for (int i = 0; i < binding.spStatus.getCount(); i++) {
                        if (binding.spStatus.getItemAtPosition(i).toString().equals(chamado.getStatus())) {
                            binding.spStatus.setSelection(i);
                            break;
                        }
                    }
                }
            });
        }).start();
    }

    private void atualizarAtendimento() {
        if (chamado == null) return;

        String novoStatus = binding.spStatus.getSelectedItem().toString();
        String solucao = binding.etSolucao.getText().toString().trim();

        chamado.setStatus(novoStatus);
        chamado.setSolucao(solucao);

        binding.btnAtualizar.setEnabled(false);
        binding.btnAtualizar.setText("Salvando...");

        new Thread(() -> {
            db.chamadoDao().update(chamado);

            // Sincronizar com a nuvem usando o parseObjectId
            String parseObjectId = chamado.getParseObjectId();
            if (parseObjectId != null && !parseObjectId.isEmpty()) {
                ParseSyncHelper syncHelper = new ParseSyncHelper(AtendimentoActivity.this);
                syncHelper.updateChamadoInCloud(parseObjectId, novoStatus);
            }

            runOnUiThread(() -> {
                binding.btnAtualizar.setEnabled(true);
                binding.btnAtualizar.setText("Salvar Atendimento");
                Toast.makeText(getApplicationContext(), "Atendimento atualizado!",
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private void confirmarExclusao() {
        if (chamado == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Confirmar Exclusão")
                .setMessage("Tem certeza que deseja excluir este chamado?")
                .setPositiveButton("Sim", (dialog, which) -> excluirChamado())
                .setNegativeButton("Não", null)
                .show();
    }

    private void excluirChamado() {
        binding.btnExcluir.setEnabled(false);

        new Thread(() -> {
            db.chamadoDao().delete(chamado);

            // Remover da nuvem usando o parseObjectId
            String parseObjectId = chamado.getParseObjectId();
            if (parseObjectId != null && !parseObjectId.isEmpty()) {
                ParseSyncHelper syncHelper = new ParseSyncHelper(AtendimentoActivity.this);
                syncHelper.deleteChamadoFromCloud(parseObjectId);
            }

            runOnUiThread(() -> {
                Toast.makeText(getApplicationContext(), "Chamado excluído com sucesso!",
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }
}
