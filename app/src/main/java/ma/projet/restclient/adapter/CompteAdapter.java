package ma.projet.restclient.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import ma.projet.restclient.R;
import ma.projet.restclient.entities.Compte;

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.CompteViewHolder> {
    public interface OnDeleteClickListener { void onDeleteClick(Compte compte); }
    public interface OnUpdateClickListener { void onUpdateClick(Compte compte); }

    private final List<Compte> comptes = new ArrayList<>();
    private final OnDeleteClickListener onDeleteClickListener;
    private final OnUpdateClickListener onUpdateClickListener;

    public CompteAdapter(OnDeleteClickListener onDelete, OnUpdateClickListener onUpdate) {
        this.onDeleteClickListener = onDelete;
        this.onUpdateClickListener = onUpdate;
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_compte, parent, false);
        return new CompteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder holder, int position) {
        holder.bind(comptes.get(position));
    }

    @Override
    public int getItemCount() { return comptes.size(); }

    public void updateData(List<Compte> newComptes) {
        comptes.clear();
        if (newComptes != null) comptes.addAll(newComptes);
        notifyDataSetChanged();
    }

    class CompteViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvId, tvSolde, tvType, tvDate;
        private final Button btnDelete, btnUpdate;

        CompteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvId);
            tvSolde = itemView.findViewById(R.id.tvSolde);
            tvType = itemView.findViewById(R.id.tvType);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnUpdate = itemView.findViewById(R.id.btnEdit);
        }

        void bind(Compte compte) {
            tvId.setText("ID: " + compte.getId());
            tvSolde.setText(String.format("Solde: %.2f", compte.getSolde()));
            tvType.setText("Type: " + compte.getType());
            tvDate.setText("Date: " + compte.getDateCreation());
            btnDelete.setOnClickListener(v -> onDeleteClickListener.onDeleteClick(compte));
            btnUpdate.setOnClickListener(v -> onUpdateClickListener.onUpdateClick(compte));
        }
    }
}
