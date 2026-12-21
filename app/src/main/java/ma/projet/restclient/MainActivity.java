package ma.projet.restclient;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private CompteAdapter adapter;
    private String currentFormat = "JSON";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompteAdapter(this::confirmDelete, this::showUpdateDialog);
        rv.setAdapter(adapter);

        RadioGroup formatGroup = findViewById(R.id.formatGroup);
        formatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            currentFormat = (checkedId == R.id.radioJson) ? "JSON" : "XML";
            loadData(currentFormat);
        });

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> showAddDialog());

        loadData(currentFormat);
    }

    private void loadData(String format) {
        new CompteRepository(format).getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    runOnUiThread(() -> adapter.updateData(response.body()));
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showAddDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_compte, null);
        EditText etSolde = view.findViewById(R.id.etSolde);
        RadioGroup rgType = view.findViewById(R.id.typeGroup);
        new AlertDialog.Builder(this)
                .setTitle("Ajouter un compte")
                .setView(view)
                .setPositiveButton("Ajouter", (d, w) -> {
                    double solde = Double.parseDouble(etSolde.getText().toString());
                    String type = (rgType.getCheckedRadioButtonId() == R.id.radioCourant) ? "COURANT" : "EPARGNE";
                    String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                    new CompteRepository(currentFormat).addCompte(new Compte(null, solde, type, date), new Callback<Compte>() {
                        @Override public void onResponse(Call<Compte> c, Response<Compte> r) { loadData(currentFormat); }
                        @Override public void onFailure(Call<Compte> c, Throwable t) {}
                    });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showUpdateDialog(Compte compte) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_compte, null);
        EditText etSolde = view.findViewById(R.id.etSolde);
        etSolde.setText(String.valueOf(compte.getSolde()));
        RadioGroup rgType = view.findViewById(R.id.typeGroup);
        new AlertDialog.Builder(this)
                .setTitle("Modifier le compte #" + compte.getId())
                .setView(view)
                .setPositiveButton("Enregistrer", (d, w) -> {
                    compte.setSolde(Double.parseDouble(etSolde.getText().toString()));
                    compte.setType((rgType.getCheckedRadioButtonId() == R.id.radioCourant) ? "COURANT" : "EPARGNE");
                    new CompteRepository(currentFormat).updateCompte(compte.getId(), compte, new Callback<Compte>() {
                        @Override public void onResponse(Call<Compte> c, Response<Compte> r) { loadData(currentFormat); }
                        @Override public void onFailure(Call<Compte> c, Throwable t) {}
                    });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void confirmDelete(Compte compte) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Supprimer le compte #" + compte.getId() + " ?")
                .setPositiveButton("Oui", (d, w) -> new CompteRepository(currentFormat).deleteCompte(compte.getId(), new Callback<Void>() {
                    @Override public void onResponse(Call<Void> c, Response<Void> r) { loadData(currentFormat); }
                    @Override public void onFailure(Call<Void> c, Throwable t) {}
                }))
                .setNegativeButton("Non", null)
                .show();
    }
}
