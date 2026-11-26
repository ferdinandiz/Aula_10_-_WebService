package com.fer.aula10_webservice;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        findViewById(R.id.btnBuscar).setOnClickListener(v -> abrir(BuscarActivity.class));
        findViewById(R.id.btnInserir).setOnClickListener(v -> abrir(InserirActivity.class));
        findViewById(R.id.btnListar).setOnClickListener(v -> abrir(ListarActivity.class));
        findViewById(R.id.btnAtualizar).setOnClickListener(v -> abrir(AtualizarActivity.class));
        findViewById(R.id.btnDeletar).setOnClickListener(v -> abrir(DeletarActivity.class));
    }

    private void abrir(Class<?> activity) {
        Intent i = new Intent(this, activity);
        startActivity(i);
    }
}