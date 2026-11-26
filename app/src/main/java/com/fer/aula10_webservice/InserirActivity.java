package com.fer.aula10_webservice;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.fer.aula10_webservice.rede.ApiClient;

import java.util.LinkedHashMap;
import java.util.Map;

public class InserirActivity  extends AppCompatActivity {
    private EditText editNome, editTelefone;
    private TextView txtMensagem;
    private Button btnInserir;
    private ProgressBar progressBar;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inserir);
        editNome = findViewById(R.id.edtNome);
        editTelefone = findViewById(R.id.edtTelefone);
        txtMensagem = findViewById(R.id.txtMensagem);
        progressBar = findViewById(R.id.progresso);
        btnInserir = findViewById(R.id.btnInserir);
        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());

        btnInserir.setOnClickListener(view -> inserir());

    }

    private void inserir() {
        String nome = editNome.getText().toString().trim();
        String telefone = editTelefone.getText().toString().trim();
        if(nome.isEmpty()){
            editNome.setError("Informe um nome!");
            return;
        }
        if(telefone.isEmpty()){
            editTelefone.setError("Informe um telefone!");
            return;
        }

        Map<String, String> parametros = new LinkedHashMap<>();
        parametros.put("nome",nome);
        parametros.put("telefone", telefone);

        ocupado(true);
        txtMensagem.setText("Cadastrando...");
        ApiClient.get("cadastrar.php", parametros, new ApiClient.Callback() {
            @Override
            public void onSuccess(String resposta) {
                if(isFinishing() || isDestroyed()) return;
                ocupado(false);
                if("Inserido".equalsIgnoreCase(resposta)){
                    txtMensagem.setText("Contato cadastrado!");
                    editNome.setText("");
                    editTelefone.setText("");
                    editNome.requestFocus();
                } else if("NaoInserido".equalsIgnoreCase(resposta)){
                    txtMensagem.setText("Contato não cadastrado!");
                } else {
                    txtMensagem.setText("Não foi possível realizar o cadastro!" +
                            "\nMensagem: "+resposta);
                }
            }

            @Override
            public void onError(String mensagem) {
                if(isFinishing() || isDestroyed()) return;
                ocupado(false);
                txtMensagem.setText("Falha de Conexão:\n"+mensagem);
            }
        });

    }

    private void ocupado(boolean valor) {
        btnInserir.setEnabled(!valor);
        progressBar.setVisibility(valor ? View.VISIBLE : View.GONE);
    }
}
