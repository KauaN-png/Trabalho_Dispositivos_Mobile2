package com.example.trabalho1;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalho1.databinding.ActivitySobreBinding;

public class SobreActivity extends AppCompatActivity {

    private ActivitySobreBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySobreBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
