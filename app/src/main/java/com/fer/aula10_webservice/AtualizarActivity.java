package com.fer.aula10_webservice;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.fer.aula10_webservice.rede.ApiClient;
import com.fer.aula10_webservice.util.Validador;

import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class AtualizarActivity extends AppCompatActivity {
    private EditText edtId, edtNome, edtTelefone;
    private Button btnCarregar, btnAtualizar;
    private TextView txtMensagem;
    private ProgressBar progresso;
    private int idCarregado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atualizar);
        edtId = findViewById(R.id.edtId);
        edtNome = findViewById(R.id.edtNome);
        edtTelefone = findViewById(R.id.edtTelefone);
        txtMensagem = findViewById(R.id.txtMensagem);
        progresso = findViewById(R.id.progresso);
        btnCarregar = findViewById(R.id.btnCarregar);
        btnAtualizar = findViewById(R.id.btnAtualizar);
        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());
        btnCarregar.setOnClickListener(v -> carregar());
        btnAtualizar.setOnClickListener(v -> atualizar());
        btnAtualizar.setEnabled(false);

        int id = getIntent().getIntExtra("id", -1);
        if (id > 0) {
            edtId.setText(String.valueOf(id));
            if (getIntent().hasExtra("nome") && getIntent().hasExtra("telefone")) {
                idCarregado = id;
                edtNome.setText(getIntent().getStringExtra("nome"));
                edtTelefone.setText(getIntent().getStringExtra("telefone"));
                btnAtualizar.setEnabled(true);
                txtMensagem.setText("Altere os dados e toque em Atualizar.");
            } else {
                carregar();
            }
        }
    }

    private void carregar() {
        int id = Validador.id(edtId.getText().toString());
        if (id < 1) { edtId.setError("Informe um ID válido"); return; }
        idCarregado = -1;
        edtNome.setText("");
        edtTelefone.setText("");
        ocupado(true);
        txtMensagem.setText("Consultando contato...");
        ApiClient.get("consultar.php", Collections.singletonMap("id", String.valueOf(id)),
                new ApiClient.Callback() {
                    @Override public void onSuccess(String resposta) {
                        if (isFinishing() || isDestroyed()) return;
                        ocupado(false);
                        try {
                            JSONObject obj = new JSONObject(resposta);
                            if (obj.optInt("id", 0) == 0) {
                                txtMensagem.setText("Contato não encontrado.");
                                return;
                            }
                            idCarregado = obj.getInt("id");
                            edtNome.setText(obj.getString("nome"));
                            edtTelefone.setText(obj.getString("telefone"));
                            btnAtualizar.setEnabled(true);
                            txtMensagem.setText("Edite nome ou telefone e atualize.");
                        } catch (Exception e) {
                            txtMensagem.setText("JSON inesperado: " + e.getMessage());
                        }
                    }
                    @Override public void onError(String mensagem) {
                        if (isFinishing() || isDestroyed()) return;
                        ocupado(false);
                        txtMensagem.setText("Falha de conexão: " + mensagem);
                    }
                });
    }

    private void atualizar() {
        int idDigitado = Validador.id(edtId.getText().toString());
        if (idCarregado <= 0 || idCarregado != idDigitado) {
            txtMensagem.setText("Carregue o ID antes de atualizar.");
            return;
        }
        String nome = edtNome.getText().toString().trim();
        String telefone = edtTelefone.getText().toString().trim();
        if (nome.isEmpty()) { edtNome.setError("Informe o nome"); return; }
        if (telefone.isEmpty()) { edtTelefone.setError("Informe o telefone"); return; }
        Map<String, String> params = new LinkedHashMap<>();
        params.put("id", String.valueOf(idCarregado));
        params.put("nome", nome);
        params.put("telefone", telefone);
        ocupado(true);
        txtMensagem.setText("Atualizando...");
        ApiClient.get("update.php", params, new ApiClient.Callback() {
            @Override public void onSuccess(String resposta) {
                if (isFinishing() || isDestroyed()) return;
                ocupado(false);
                if ("atualizado".equalsIgnoreCase(resposta)) {
                    Toast.makeText(AtualizarActivity.this, "Contato atualizado!", Toast.LENGTH_SHORT).show();
                    finish();
                } else txtMensagem.setText("Resposta do PHP: " + resposta);
            }
            @Override public void onError(String mensagem) {
                if (isFinishing() || isDestroyed()) return;
                ocupado(false);
                txtMensagem.setText("Falha de conexão: " + mensagem);
            }
        });
    }

    private void ocupado(boolean valor) {
        progresso.setVisibility(valor ? View.VISIBLE : View.GONE);
        btnCarregar.setEnabled(!valor);
        btnAtualizar.setEnabled(!valor && idCarregado > 0);
    }
}
