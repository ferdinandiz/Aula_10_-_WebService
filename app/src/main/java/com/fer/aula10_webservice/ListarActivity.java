package com.fer.aula10_webservice;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fer.aula10_webservice.adapter.PessoaAdapter;
import com.fer.aula10_webservice.model.Pessoa;
import com.fer.aula10_webservice.rede.ApiClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListarActivity extends AppCompatActivity {
    private PessoaAdapter adapter;
    private TextView txtMensagem, txtTotal;
    private ProgressBar progresso;
    private Button btnAtualizarLista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);
        txtMensagem = findViewById(R.id.txtMensagem);
        txtTotal = findViewById(R.id.txtTotal);
        progresso = findViewById(R.id.progresso);
        btnAtualizarLista = findViewById(R.id.btnAtualizarLista);
        RecyclerView recycler = findViewById(R.id.recyclerPessoas);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PessoaAdapter(new ArrayList<>(), new PessoaAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Pessoa pessoa) {
                Intent intent = new Intent(ListarActivity.this, AtualizarActivity.class);
                intent.putExtra("id", pessoa.getId());
                intent.putExtra("nome", pessoa.getNome());
                intent.putExtra("telefone", pessoa.getTelefone());
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(Pessoa pessoa) {
                Intent intent = new Intent(ListarActivity.this, DeletarActivity.class);
                intent.putExtra("id", pessoa.getId());
                intent.putExtra("nome", pessoa.getNome());
                intent.putExtra("telefone", pessoa.getTelefone());
                startActivity(intent);
            }
        });

        recycler.setAdapter(adapter);
        findViewById(R.id.btnVoltar).setOnClickListener(v->finish());
        findViewById(R.id.btnNovoContato).setOnClickListener(
                v-> startActivity(new Intent(ListarActivity.this, InserirActivity.class))
        );
        btnAtualizarLista.setOnClickListener( v-> carregar());
    }

    private void carregar() {
        ocupado(true);
        txtMensagem.setText("Carregando...");
        ApiClient.get("listar.php", Collections.emptyMap(), new ApiClient.Callback() {
            @Override
            public void onSuccess(String resposta) {
                if(isFinishing() || isDestroyed()) return;
                ocupado(false);
                try {
                    List<Pessoa> novaLista = new ArrayList<>();
                    if(resposta.startsWith("{")){
                        JSONObject raiz = new JSONObject(resposta);
                        JSONArray array = raiz.getJSONArray("pessoa");
                        for(int i = 0; i < array.length(); i++){
                            JSONObject obj = array.getJSONObject(i);
                            novaLista.add(new Pessoa(
                                    obj.getInt("id"), obj.getString("nome"), obj.getString("telefone")
                            ));
                        }
                    } else if ("[]".equalsIgnoreCase(resposta)){
                        throw new IllegalArgumentException("Formato JSON inválido");
                    }
                    adapter.atualizarLista(novaLista);
                    txtTotal.setText(novaLista.size() + " contatos");
                    txtMensagem.setText(
                            novaLista.isEmpty() ?
                                    "A lista está vazia! Insira contatos!" :
                                    "Toque para editar e mantenha pressionado para excluir!"
                    );
                } catch (Exception erro) {
                    txtMensagem.setText("Erro ao carregar JSON");
                }
            }

            @Override
            public void onError(String mensagem) {
                if(isFinishing() || isDestroyed()) return;
                ocupado(false);
                txtMensagem.setText("Falha de conexão: " + mensagem);
            }
        });
    }

    private void ocupado(boolean valor) {
        btnAtualizarLista.setEnabled(!valor);
        progresso.setVisibility(valor ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }
}
