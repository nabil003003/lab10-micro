package ma.projet.restclient.repository;

import java.util.List;
import ma.projet.restclient.api.CompteService;
import ma.projet.restclient.config.RetrofitClient;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CompteRepository {
    private final CompteService compteService;
    private final String format;

    public CompteRepository(String converterType) {
        this.format = converterType;
        this.compteService = RetrofitClient.getClient(converterType).create(CompteService.class);
    }

    public void getAllCompte(Callback<List<Compte>> callback) {
        if ("JSON".equalsIgnoreCase(format)) {
            compteService.getAllCompteJson().enqueue(callback);
        } else {
            compteService.getAllCompteXml().enqueue(new Callback<CompteList>() {
                @Override
                public void onResponse(Call<CompteList> call, Response<CompteList> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        callback.onResponse(null, Response.success(response.body().getComptes()));
                    } else {
                        callback.onFailure(null, new RuntimeException("XML response error"));
                    }
                }

                @Override
                public void onFailure(Call<CompteList> call, Throwable t) {
                    callback.onFailure(null, t);
                }
            });
        }
    }

    public void addCompte(Compte compte, Callback<Compte> callback) {
        compteService.addCompte(compte).enqueue(callback);
    }

    public void updateCompte(Long id, Compte compte, Callback<Compte> callback) {
        compteService.updateCompte(id, compte).enqueue(callback);
    }

    public void deleteCompte(Long id, Callback<Void> callback) {
        compteService.deleteCompte(id).enqueue(callback);
    }
}
