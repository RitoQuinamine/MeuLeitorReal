package com.example.meuleitorreal;

import com.example.meuleitorreal.presenter.MusicPresenter;
import com.example.meuleitorreal.view.contract.MusicContract;
import com.example.meuleitorreal.MusicaAdapter;
import com.example.meuleitorreal.Musica;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MainActivity extends AppCompatActivity implements MusicContract.View, MusicaAdapter.OnItemClickListener {

    private MusicPresenter presenter;

    private TextView tituloMusica, nomeArtista, tempoAtualText, tempoTotalText;
    private SeekBar seekBar;
    private ImageButton btnPlayPause, btnProxima, btnAnterior, btnShuffle, btnRepeat;
    private RecyclerView recyclerViewMusicas;
    private MusicaAdapter musicaAdapter;
    private ImageView albumCover;

    private Animation rotacaoAnimacao;
    private boolean animacaoRodando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        presenter = new MusicPresenter(this);
        inicializarViews();
        configurarListeners();
        configurarAnimacao();

        presenter.carregarMusicas();
    }

    // NOVO MÉTODO: Criar menu com SearchView
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        // Configurar SearchView
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setQueryHint("Buscar músicas...");
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                presenter.buscarMusicas(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Busca em tempo real
                if (newText.isEmpty()) {
                    presenter.limparBusca();
                } else {
                    presenter.buscarMusicas(newText);
                }
                return true;
            }
        });

        // Listener para quando o SearchView é fechado
        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                presenter.limparBusca();
                return true;
            }
        });

        return true;
    }

    private void inicializarViews() {
        tituloMusica = findViewById(R.id.song_title);
        nomeArtista = findViewById(R.id.artist_name);
        tempoAtualText = findViewById(R.id.current_time);
        tempoTotalText = findViewById(R.id.total_time);
        seekBar = findViewById(R.id.seek_bar);
        btnPlayPause = findViewById(R.id.btn_play_pause);
        btnProxima = findViewById(R.id.btn_next);
        btnAnterior = findViewById(R.id.btn_previous);
        btnShuffle = findViewById(R.id.btn_shuffle);
        btnRepeat = findViewById(R.id.btn_repeat);
        recyclerViewMusicas = findViewById(R.id.recycler_view_musicas);
        albumCover = findViewById(R.id.album_cover);

        recyclerViewMusicas.setLayoutManager(new LinearLayoutManager(this));
        musicaAdapter = new MusicaAdapter(new java.util.ArrayList<Musica>(), this);
        recyclerViewMusicas.setAdapter(musicaAdapter);
    }

    private void configurarAnimacao() {
        rotacaoAnimacao = new RotateAnimation(
                0f, 360f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );

        rotacaoAnimacao.setDuration(8000);
        rotacaoAnimacao.setRepeatCount(Animation.INFINITE);
        rotacaoAnimacao.setRepeatMode(Animation.RESTART);
        rotacaoAnimacao.setInterpolator(new LinearInterpolator());
    }

    private void configurarListeners() {
        btnPlayPause.setOnClickListener(v -> presenter.playPause());
        btnProxima.setOnClickListener(v -> presenter.proxima());
        btnAnterior.setOnClickListener(v -> presenter.anterior());
        btnShuffle.setOnClickListener(v -> presenter.toggleShuffle());
        btnRepeat.setOnClickListener(v -> presenter.toggleRepeat());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    presenter.seekPara(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    @Override
    public void atualizarInfoMusica(String titulo, String artista) {
        runOnUiThread(() -> {
            tituloMusica.setText(titulo);
            nomeArtista.setText(artista);
        });
    }

    @Override
    public void atualizarBotaoPlay(boolean estaTocando) {
        runOnUiThread(() -> {
            btnPlayPause.setImageResource(estaTocando ? R.drawable.ic_pause : R.drawable.ic_play);
        });
    }

    @Override
    public void atualizarSeekBar(int progresso, int maximo) {
        runOnUiThread(() -> {
            seekBar.setMax(maximo);
            seekBar.setProgress(progresso);
        });
    }

    @Override
    public void atualizarTempo(String tempoAtual, String tempoTotal) {
        runOnUiThread(() -> {
            this.tempoAtualText.setText(tempoAtual);
            this.tempoTotalText.setText(tempoTotal);
        });
    }

    @Override
    public void atualizarBotaoShuffle(boolean ativo) {
        runOnUiThread(() -> {
            int cor = ativo ? getResources().getColor(android.R.color.holo_green_light) :
                    getResources().getColor(android.R.color.white);
            btnShuffle.setColorFilter(cor);
        });
    }

    @Override
    public void atualizarBotaoRepeat(boolean ativo) {
        runOnUiThread(() -> {
            int cor = ativo ? getResources().getColor(android.R.color.holo_green_light) :
                    getResources().getColor(android.R.color.white);
            btnRepeat.setColorFilter(cor);
        });
    }

    @Override
    public void mostrarMensagem(String mensagem) {
        runOnUiThread(() -> {
            Toast.makeText(MainActivity.this, mensagem, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void atualizarListaMusicas(List<Musica> musicas) {
        runOnUiThread(() -> {
            musicaAdapter = new MusicaAdapter(musicas, this);
            recyclerViewMusicas.setAdapter(musicaAdapter);
        });
    }

    // NOVO MÉTODO: Mostrar resultados da busca
    @Override
    public void mostrarResultadoBusca(List<Musica> resultados) {
        runOnUiThread(() -> {
            musicaAdapter = new MusicaAdapter(resultados, this);
            recyclerViewMusicas.setAdapter(musicaAdapter);
        });
    }

    @Override
    public void iniciarAnimacaoCapa() {
        runOnUiThread(() -> {
            if (!animacaoRodando) {
                albumCover.startAnimation(rotacaoAnimacao);
                animacaoRodando = true;
            }
        });
    }

    @Override
    public void pararAnimacaoCapa() {
        runOnUiThread(() -> {
            if (animacaoRodando) {
                albumCover.clearAnimation();
                animacaoRodando = false;
            }
        });
    }

    @Override
    public void onItemClick(int position) {
        presenter.selecionarMusica(position);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (animacaoRodando) {
            albumCover.clearAnimation();
        }
        presenter.onDestroy();
    }
}