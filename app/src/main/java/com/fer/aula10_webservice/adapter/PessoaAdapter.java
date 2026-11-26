package com.fer.aula10_webservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fer.aula10_webservice.R;
import com.fer.aula10_webservice.model.Pessoa;

import java.util.List;

public class PessoaAdapter extends RecyclerView.Adapter<PessoaAdapter.ViewHolder> {
    public interface OnItemClickListener {
        void onItemClick(Pessoa pessoa);
        void onItemLongClick(Pessoa pessoa);
    }

    private final List<Pessoa> lista;
    private final OnItemClickListener listener;

    public PessoaAdapter(List<Pessoa> lista, OnItemClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pessoa, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pessoa pessoa = lista.get(position);
        holder.txtNome.setText(pessoa.getNome());
        holder.txtTelefone.setText(pessoa.getTelefone());
        holder.txtId.setText("ID " + pessoa.getId());

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onItemClick(lista.get(pos));
        });
        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return false;
            listener.onItemLongClick(lista.get(pos));
            return true;
        });
    }

    @Override
    public int getItemCount() { return lista.size(); }

    public void atualizarLista(List<Pessoa> novaLista) {
        lista.clear();
        lista.addAll(novaLista);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView txtNome, txtTelefone, txtId;

        ViewHolder(View itemView) {
            super(itemView);
            txtNome = itemView.findViewById(R.id.txtNome);
            txtTelefone = itemView.findViewById(R.id.txtTelefone);
            txtId = itemView.findViewById(R.id.txtId);
        }
    }
}
