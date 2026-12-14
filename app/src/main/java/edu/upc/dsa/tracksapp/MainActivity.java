package edu.upc.dsa.tracksapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements MyAdapter.OnTrackListener {

    private static final String TAG = "MainActivity";

    private MyAdapter adapter;
    private ProgressBar progressBar;
    private TracksService service;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        service = ApiClient.getService();
        progressBar = findViewById(R.id.progressBar);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        adapter = new MyAdapter(this);
        recyclerView.setAdapter(adapter);

        Button btnAfegir = findViewById(R.id.btnAfegir);
        btnAfegir.setOnClickListener(v -> {
            // sense id -> la TrackActivity crea un track nou
            startActivity(new Intent(this, TrackActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // es recarrega cada cop que tornem de la TrackActivity
        carregarTracks();
    }

    private void carregarTracks() {
        progressBar.setVisibility(View.VISIBLE);

        service.getTracks().enqueue(new Callback<List<Track>>() {
            @Override
            public void onResponse(Call<List<Track>> call, Response<List<Track>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setData(response.body());
                } else {
                    Log.e(TAG, "Error getTracks: " + response.code());
                    Toast.makeText(MainActivity.this, "Error " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Track>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "onFailure", t);
                Toast.makeText(MainActivity.this, R.string.error_connexio, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onTrackClick(Track track) {
        Intent intent = new Intent(this, TrackActivity.class);
        intent.putExtra(TrackActivity.EXTRA_ID, track.getId());
        startActivity(intent);
    }

    @Override
    public void onTrackDelete(Track track) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.esborrar)
                .setMessage("Vols esborrar \"" + track.getTitle() + "\"?")
                .setPositiveButton("Sí", (dialog, which) -> esborrarTrack(track))
                .setNegativeButton("No", null)
                .show();
    }

    private void esborrarTrack(Track track) {
        service.deleteTrack(track.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    adapter.remove(track);
                    Toast.makeText(MainActivity.this, "Track esborrat", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Error " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "onFailure delete", t);
                Toast.makeText(MainActivity.this, R.string.error_connexio, Toast.LENGTH_LONG).show();
            }
        });
    }
}
