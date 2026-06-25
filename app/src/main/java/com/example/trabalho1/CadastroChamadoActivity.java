package com.example.trabalho1;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.trabalho1.databinding.ActivityCadastroDemandaBinding;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CadastroChamadoActivity extends AppCompatActivity {

    private ActivityCadastroDemandaBinding binding;
    private AppDatabase db;

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private String currentPhotoPath;
    private String currentPhotoFileName;

    // Launcher para solicitar permissão de câmera em runtime
    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    capturarFoto();
                } else {
                    Snackbar.make(binding.getRoot(),
                            "Permissão de câmera necessária para capturar fotos",
                            Snackbar.LENGTH_LONG)
                            .setAction("Configurações", v -> {
                                Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                intent.setData(Uri.parse("package:" + getPackageName()));
                                startActivity(intent);
                            })
                            .show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCadastroDemandaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Novo Chamado");
        }

        db = AppDatabase.getInstance(this);

        // Configurar Spinner de Status
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spStatus.setAdapter(statusAdapter);

        binding.btnCapturarFoto.setOnClickListener(v -> solicitarPermissaoCamera());
        binding.btnSalvar.setOnClickListener(v -> salvarChamado());

        // Restaurar estado após rotação
        if (savedInstanceState != null) {
            currentPhotoPath = savedInstanceState.getString("currentPhotoPath");
            currentPhotoFileName = savedInstanceState.getString("currentPhotoFileName");
            if (currentPhotoPath != null) {
                binding.ivFotoPreview.setImageURI(Uri.fromFile(new File(currentPhotoPath)));
                binding.ivFotoPreview.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("currentPhotoPath", currentPhotoPath);
        outState.putString("currentPhotoFileName", currentPhotoFileName);
    }

    private void solicitarPermissaoCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            capturarFoto();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void capturarFoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Erro ao criar arquivo de foto", Toast.LENGTH_SHORT).show();
                return;
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        } else {
            Toast.makeText(this, "Câmera não disponível", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Uri imageUri = Uri.fromFile(new File(currentPhotoPath));
            binding.ivFotoPreview.setImageURI(imageUri);
            binding.ivFotoPreview.setVisibility(View.VISIBLE);
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        currentPhotoFileName = image.getName();
        return image;
    }

    private void salvarChamado() {
        // Limpar erros anteriores
        binding.tilTitulo.setError(null);
        binding.tilLocal.setError(null);
        binding.tilDescricao.setError(null);

        String titulo = binding.etTitulo.getText().toString().trim();
        String local = binding.etLocal.getText().toString().trim();
        String descricao = binding.etDescricao.getText().toString().trim();
        String status = binding.spStatus.getSelectedItem().toString();

        boolean hasError = false;

        if (titulo.isEmpty()) {
            binding.tilTitulo.setError("O título é obrigatório");
            hasError = true;
        }
        if (local.isEmpty()) {
            binding.tilLocal.setError("O local é obrigatório");
            hasError = true;
        }
        if (descricao.isEmpty()) {
            binding.tilDescricao.setError("A descrição é obrigatória");
            hasError = true;
        }

        if (hasError) {
            Toast.makeText(CadastroChamadoActivity.this,
                    "Por favor, preencha todos os campos", Toast.LENGTH_LONG).show();
            return;
        }

        // Mostrar indicador de loading
        binding.btnSalvar.setEnabled(false);
        binding.btnSalvar.setText("Salvando...");

        String dataAtual = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        Chamado novoChamado = new Chamado(titulo, dataAtual, descricao, local, "Chamado");
        novoChamado.setStatus(status);

        String imageFileName = null;
        if (currentPhotoPath != null && !currentPhotoFileName.isEmpty()) {
            imageFileName = currentPhotoFileName;
            novoChamado.setImagePath(currentPhotoPath);
        }

        final String finalImageFileName = imageFileName;
        final Chamado chamadoFinal = novoChamado;

        new Thread(() -> {
            // 1. Salvar no SQLite local
            db.chamadoDao().insert(chamadoFinal);
            final int localId = chamadoFinal.getId();

            // 2. Sincronizar com Parse (Back4App)
            ParseSyncHelper parseHelper = new ParseSyncHelper(CadastroChamadoActivity.this);
            parseHelper.saveChamadoToCloud(chamadoFinal, finalImageFileName,
                    new ParseSyncHelper.OnCloudSaveListener() {
                        @Override
                        public void onSuccess(String parseObjectId) {
                            // 3. Salvar o parseObjectId localmente
                            new Thread(() -> {
                                db.chamadoDao().updateParseObjectId(localId, parseObjectId);
                            }).start();

                            runOnUiThread(() -> {
                                binding.btnSalvar.setEnabled(true);
                                binding.btnSalvar.setText("Cadastrar Chamado");
                                Toast.makeText(CadastroChamadoActivity.this,
                                        "Chamado cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                        }

                        @Override
                        public void onError(String errorMessage) {
                            runOnUiThread(() -> {
                                binding.btnSalvar.setEnabled(true);
                                binding.btnSalvar.setText("Cadastrar Chamado");
                                // Avisa que salvou local mas cloud falhou
                                Toast.makeText(CadastroChamadoActivity.this,
                                        "Chamado salvo localmente. Erro na nuvem: " + errorMessage,
                                        Toast.LENGTH_LONG).show();
                                finish();
                            });
                        }
                    });
        }).start();
    }
}
