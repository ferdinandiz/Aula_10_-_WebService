package com.fer.aula10_webservice;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.fer.aula10_webservice.rede.ApiClient;
import com.fer.aula10_webservice.util.Validador;

import org.json.JSONObject;

import java.util.Collections;

public class DeletarActivity extends AppCompatActivity {
    private EditText edtId;
    private TextView txtContato, txtMensagem;
    private Button btnConferir, btnExcluir;
    private ProgressBar progresso;
    private int idSelecionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deletar);
        edtId = findViewById(R.id.edtId);
        txtContato = findViewById(R.id.txtContato);
        txtMensagem = findViewById(R.id.txtMensagem);
        btnConferir = findViewById(R.id.btnConferir);
        btnExcluir = findViewById(R.id.btnExcluir);
        progresso = findViewById(R.id.progresso);
        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());
        btnConferir.setOnClickListener(v -> conferir());
        btnExcluir.setOnClickListener(v -> confirmarExclusao());
        btnExcluir.setEnabled(false);

        int id = getIntent().getIntExtra("id", -1);
        if (id > 0) {
            edtId.setText(String.valueOf(id));
            if (getIntent().hasExtra("nome") && getIntent().hasExtra("telefone")) {
                idSelecionado = id;
                txtContato.setText(getIntent().getStringExtra("nome") + " · "
                        + getIntent().getStringExtra("telefone"));
                btnExcluir.setEnabled(true);
                txtMensagem.setText("Confirme a exclusão deste contato.");
            } else conferir();
        }
    }

    private void conferir() {
        int id = Validador.id(edtId.getText().toString());
        if (id < 1) { edtId.setError("Informe um ID válido"); return; }
        idSelecionado = -1;
        txtContato.setText("");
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
                                txtMensagem.setText("Contato não encontrado.");
                                return;
                            }
                            idSelecionado = obj.getInt("id");
                            txtContato.setText(obj.getString("nome") + " · "
                                    + obj.getString("telefone"));
                            btnExcluir.setEnabled(true);
                            txtMensagem.setText("Confira os dados antes de excluir.");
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

    private void confirmarExclusao() {
        int idDigitado = Validador.id(edtId.getText().toString());
        if (idSelecionado < 1 || idSelecionado != idDigitado) {
            txtMensagem.setText("Confira o ID do contato antes de excluir.");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Excluir contato " + idSelecionado + "?")
                .setMessage("Esta operação será realizada no banco compartilhado da turma.")
                .setPositiveButton("Excluir", (dialog, which) -> excluir())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluir() {
        int id = idSelecionado;
        ocupado(true);
        txtMensagem.setText("Excluindo...");
        ApiClient.get("deletar.php", Collections.singletonMap("id", String.valueOf(id)),
                new ApiClient.Callback() {
                    @Override public void onSuccess(String resposta) {
                        if (isFinishing() || isDestroyed()) return;
                        ocupado(false);
                        switch (resposta) {
                            case "excluido":
                                Toast.makeText(DeletarActivity.this, "Contato excluído!", Toast.LENGTH_SHORT).show();
                                finish();
                                break;
                            case "naoExiste":
                                txtMensagem.setText("O contato já não existe no servidor.");
                                idSelecionado = -1;
                                btnExcluir.setEnabled(false);
                                break;
                            default:
                                txtMensagem.setText("Resposta do PHP: " + resposta);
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
        progresso.setVisibility(valor ? View.VISIBLE : View.GONE);
        btnConferir.setEnabled(!valor);
        btnExcluir.setEnabled(!valor && idSelecionado > 0);
    }
}
