package edu.upc.dsa.tracksapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Serveix tant per crear un track nou com per editar-ne un
public class TrackActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "trackId";
    private static final String TAG = "TrackActivity";

    private EditText editTitol;
    private EditText editCantant;
    private TextView txtId;

    private TracksService service;
    private String trackId;   // null si es un track nou

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        service = ApiClient.getService();

        txtId = findViewById(R.id.txtId);
        editTitol = findViewById(R.id.editTitol);
        editCantant = findViewById(R.id.editCantant);
        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnEsborrar = findViewById(R.id.btnEsborrar);

        trackId = getIntent().getStringExtra(EXTRA_ID);

        if (trackId == null) {
            setTitle(R.string.nou_track);
            btnEsborrar.setVisibility(View.GONE);
        } else {
            setTitle(R.string.editar_track);
            txtId.setText("id: " + trackId);
            carregarTrack();
        }

        btnGuardar.setOnClickListener(v -> guardar());
        btnEsborrar.setOnClickListener(v -> esborrar());
    }

    private void carregarTrack() {
        service.getTrack(trackId).enqueue(new Callback<Track>() {
            @Override
            public void onResponse(Call<Track> call, Response<Track> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Track t = response.body();
                    editTitol.setText(t.getTitle());
                    editCantant.setText(t.getSinger());
                } else {
                    Toast.makeText(TrackActivity.this, "Track no trobat", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<Track> call, Throwable t) {
                Log.e(TAG, "onFailure getTrack", t);
                Toast.makeText(TrackActivity.this, R.string.error_connexio, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void guardar() {
        String titol = editTitol.getText().toString().trim();
        String cantant = editCantant.getText().toString().trim();

        if (titol.isEmpty() || cantant.isEmpty()) {
            Toast.makeText(this, R.string.camps_buits, Toast.LENGTH_SHORT).show();
            return;
        }

        Track track = new Track(titol, cantant);

        if (trackId == null) {
            // POST /tracks
            service.addTrack(track).enqueue(new Callback<Track>() {
                @Override
                public void onResponse(Call<Track> call, Response<Track> response) {
                    resultat(response.isSuccessful(), "Track afegit", response.code());
                }

                @Override
                public void onFailure(Call<Track> call, Throwable t) {
                    Log.e(TAG, "onFailure addTrack", t);
                    Toast.makeText(TrackActivity.this, R.string.error_connexio, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // PUT /tracks (l'id va dins del body)
            track.setId(trackId);
            service.updateTrack(track).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    resultat(response.isSuccessful(), "Track actualitzat", response.code());
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "onFailure updateTrack", t);
                    Toast.makeText(TrackActivity.this, R.string.error_connexio, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void esborrar() {
        service.deleteTrack(trackId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                resultat(response.isSuccessful(), "Track esborrat", response.code());
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "onFailure deleteTrack", t);
                Toast.makeText(TrackActivity.this, R.string.error_connexio, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void resultat(boolean ok, String missatge, int codi) {
        if (ok) {
            Toast.makeText(this, missatge, Toast.LENGTH_SHORT).show();
            finish();   // tornem a la llista i es recarrega a onResume
        } else {
            Toast.makeText(this, "Error " + codi, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
