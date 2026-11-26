package com.fer.aula10_webservice;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.fer.aula10_webservice.model.Pessoa;
import com.fer.aula10_webservice.rede.ApiClient;
import com.fer.aula10_webservice.util.Validador;

import org.json.JSONObject;

import java.util.Collections;

public class BuscarActivity extends AppCompatActivity {
    private EditText edtId;
    private TextView txtNome, txtTelefone, txtMensagem;
    private Button btnBuscar;
    private ProgressBar progresso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar);
        edtId = findViewById(R.id.edtId);
        txtNome = findViewById(R.id.txtNome);
        txtTelefone = findViewById(R.id.txtTelefone);
        txtMensagem = findViewById(R.id.txtMensagem);
        btnBuscar = findViewById(R.id.btnBuscar);
        progresso = findViewById(R.id.progresso);
        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());
        btnBuscar.setOnClickListener(v -> buscar());
    }

    private void buscar() {
        int id = Validador.id(edtId.getText().toString());
        if (id <= 0) {
            edtId.setError("Informe um ID válido");
            return;
        }
        txtNome.setText("");
        txtTelefone.setText("");
        ocupado(true);
        txtMensagem.setText("Consultando...");

        ApiClient.get("consultar.php", Collections.singletonMap("id", String.valueOf(id)),
                new ApiClient.Callback() {
                    @Override public void onSuccess(String resposta) {
                        if (isFinishing() || isDestroyed()) return;
                        ocupado(false);
                        try {
                            JSONObject obj = new JSONObject(resposta);
                            if (obj.optInt("id", 0) == 0) {
                                txtMensagem.setText("Contato não registrado.");
                                return;
                            }
                            Pessoa pessoa = new Pessoa(obj.getInt("id"),
                                    obj.getString("nome"), obj.getString("telefone"));
                            txtNome.setText(pessoa.getNome());
                            txtTelefone.setText(pessoa.getTelefone());
                            txtMensagem.setText("Contato encontrado (ID " + pessoa.getId() + ").");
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

    private void ocupado(boolean valor) {
        btnBuscar.setEnabled(!valor);
        progresso.setVisibility(valor ? View.VISIBLE : View.GONE);
    }
}
