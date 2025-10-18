package com.example.meuleitorreal.presenter;

import com.example.meuleitorreal.Musica;
import com.example.meuleitorreal.view.contract.MusicContract;
import android.media.MediaPlayer;
import android.os.Handler;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MusicPresenter implements MusicContract.Presenter {
    private MusicContract.View view;
    private MediaPlayer mediaPlayer;
    private List<Musica> musicas;
    private List<Musica> musicasOriginal;
    private List<Musica> musicasFiltradas; // NOVO: Lista para resultados de busca
    private int musicaAtualIndex = -1;
    private boolean estaTocando = false;
    private boolean isShuffleOn = false;
    private boolean isRepeatOn = false;
    private boolean estaPreparando = false;
    private boolean emModoBusca = false; // NOVO: Controla se está em modo de busca

    private List<Integer> ordemShuffle;
    private int indiceShuffleAtual = -1;

    private Handler seekBarHandler = new Handler();
    private Runnable atualizarSeekBar = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && estaTocando && mediaPlayer.isPlaying()) {
                try {
                    int posicaoAtual = mediaPlayer.getCurrentPosition();
                    int duracaoTotal = mediaPlayer.getDuration();

                    view.atualizarSeekBar(posicaoAtual, duracaoTotal);

                    String tempoAtual = formatarTempo(posicaoAtual);
                    String tempoTotal = formatarTempo(duracaoTotal);
                    view.atualizarTempo(tempoAtual, tempoTotal);
                } catch (IllegalStateException e) {
                    // Ignora erro quando o MediaPlayer não está em estado válido
                }
            }
            seekBarHandler.postDelayed(this, 1000);
        }
    };

    public MusicPresenter(MusicContract.View view) {
        this.view = view;
        this.mediaPlayer = new MediaPlayer();
        this.musicas = new ArrayList<>();
        this.musicasOriginal = new ArrayList<>();
        this.musicasFiltradas = new ArrayList<>(); // NOVO: Inicializar lista de busca
        this.ordemShuffle = new ArrayList<>();
        configurarMediaPlayer();
    }

    private void configurarMediaPlayer() {
        mediaPlayer.setOnCompletionListener(mp -> {
            estaTocando = false;
            seekBarHandler.removeCallbacks(atualizarSeekBar);
            view.pararAnimacaoCapa();

            if (isRepeatOn) {
                tocarMusica(musicaAtualIndex);
            } else {
                proxima();
            }
        });

        mediaPlayer.setOnErrorListener((mp, what, extra) -> {
            estaTocando = false;
            estaPreparando = false;
            seekBarHandler.removeCallbacks(atualizarSeekBar);
            view.pararAnimacaoCapa();
            view.mostrarMensagem("Erro ao reproduzir música");
            return true;
        });
    }

    @Override
    public void carregarMusicas() {
        musicas.clear();
        musicasOriginal.clear();
        musicasFiltradas.clear();
        ordemShuffle.clear();
        emModoBusca = false;

        // Adicionar músicas de exemplo
        musicas.add(new Musica("Song 1 - Relax", "SoundHelix",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", 183000));
        musicas.add(new Musica("Song 2 - Energy", "SoundHelix",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3", 192000));
        musicas.add(new Musica("Song 3 - Melody", "SoundHelix",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3", 205000));
        musicas.add(new Musica("Song 4 - Rhythm", "SoundHelix",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3", 178000));
        musicas.add(new Musica("Song 5 - Harmony", "SoundHelix",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3", 195000));
        // Adicionando mais músicas para melhorar a busca
        musicas.add(new Musica("Rock Song", "Rock Band",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3", 210000));
        musicas.add(new Musica("Jazz Melody", "Jazz Artist",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3", 245000));
        musicas.add(new Musica("Pop Hit", "Pop Singer",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3", 195000));
        musicas.add(new Musica("Classical Symphony", "Classical Composer",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3", 300000));
        musicas.add(new Musica("Electronic Beat", "EDM Producer",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3", 220000));

        musicasOriginal.addAll(musicas);

        view.mostrarMensagem(musicas.size() + " músicas carregadas!");
        view.atualizarListaMusicas(musicas);
    }

    @Override
    public List<Musica> getMusicas() {
        if (emModoBusca) {
            return new ArrayList<>(musicasFiltradas);
        }
        return new ArrayList<>(musicas);
    }

    @Override
    public void selecionarMusica(int position) {
        if (emModoBusca && !musicasFiltradas.isEmpty()) {
            // Encontrar a posição real da música na lista original
            Musica musicaSelecionada = musicasFiltradas.get(position);
            int posicaoReal = musicas.indexOf(musicaSelecionada);
            if (posicaoReal != -1) {
                tocarMusica(posicaoReal);
            }
        } else {
            tocarMusica(position);
        }
    }

    // NOVO MÉTODO: Buscar músicas
    @Override
    public void buscarMusicas(String query) {
        if (query == null || query.trim().isEmpty()) {
            limparBusca();
            return;
        }

        String termoBusca = query.toLowerCase().trim();
        musicasFiltradas.clear();

        for (Musica musica : musicas) {
            if (musica.getTitulo().toLowerCase().contains(termoBusca) ||
                    musica.getArtista().toLowerCase().contains(termoBusca)) {
                musicasFiltradas.add(musica);
            }
        }

        emModoBusca = true;
        view.mostrarResultadoBusca(musicasFiltradas);

        if (musicasFiltradas.isEmpty()) {
            view.mostrarMensagem("Nenhuma música encontrada para: " + query);
        } else {
            view.mostrarMensagem("Encontradas " + musicasFiltradas.size() + " músicas");
        }
    }

    // NOVO MÉTODO: Limpar busca
    @Override
    public void limparBusca() {
        emModoBusca = false;
        musicasFiltradas.clear();
        view.atualizarListaMusicas(musicas);
        view.mostrarMensagem("Busca limpa");
    }

    @Override
    public void playPause() {
        if (musicas.isEmpty() || musicaAtualIndex == -1) {
            if (!musicas.isEmpty()) {
                tocarMusica(0);
            } else {
                view.mostrarMensagem("Nenhuma música disponível");
            }
            return;
        }

        if (estaPreparando) {
            view.mostrarMensagem("Aguarde, música carregando...");
            return;
        }

        if (estaTocando) {
            pausarMusica();
        } else {
            retomarMusica();
        }
    }

    private void pausarMusica() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            estaTocando = false;
            seekBarHandler.removeCallbacks(atualizarSeekBar);
            view.atualizarBotaoPlay(false);
            view.pararAnimacaoCapa();
        }
    }

    private void retomarMusica() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            estaTocando = true;
            seekBarHandler.post(atualizarSeekBar);
            view.atualizarBotaoPlay(true);
            view.iniciarAnimacaoCapa();
        }
    }

    @Override
    public void proxima() {
        if (musicas.isEmpty() || estaPreparando) {
            return;
        }

        if (isShuffleOn && !ordemShuffle.isEmpty()) {
            proximaMusicaShuffle();
        } else {
            int proximaIndex = (musicaAtualIndex + 1) % musicas.size();
            tocarMusica(proximaIndex);
        }
    }

    @Override
    public void anterior() {
        if (musicas.isEmpty() || estaPreparando) {
            return;
        }

        if (isShuffleOn && !ordemShuffle.isEmpty()) {
            anteriorMusicaShuffle();
        } else {
            int anteriorIndex = musicaAtualIndex - 1;
            if (anteriorIndex < 0) {
                anteriorIndex = musicas.size() - 1;
            }
            tocarMusica(anteriorIndex);
        }
    }

    private void proximaMusicaShuffle() {
        indiceShuffleAtual = (indiceShuffleAtual + 1) % ordemShuffle.size();
        int proximaIndex = ordemShuffle.get(indiceShuffleAtual);
        tocarMusica(proximaIndex);
    }

    private void anteriorMusicaShuffle() {
        indiceShuffleAtual = (indiceShuffleAtual - 1 + ordemShuffle.size()) % ordemShuffle.size();
        int anteriorIndex = ordemShuffle.get(indiceShuffleAtual);
        tocarMusica(anteriorIndex);
    }

    @Override
    public void toggleShuffle() {
        isShuffleOn = !isShuffleOn;

        if (isShuffleOn) {
            gerarOrdemShuffle();
            view.mostrarMensagem("Shuffle ativado");
        } else {
            musicas.clear();
            musicas.addAll(musicasOriginal);
            view.mostrarMensagem("Shuffle desativado");
        }

        view.atualizarBotaoShuffle(isShuffleOn);
    }

    @Override
    public void toggleRepeat() {
        isRepeatOn = !isRepeatOn;
        view.atualizarBotaoRepeat(isRepeatOn);
        view.mostrarMensagem(isRepeatOn ? "Repeat ativado" : "Repeat desativado");
    }

    private void gerarOrdemShuffle() {
        ordemShuffle.clear();

        for (int i = 0; i < musicas.size(); i++) {
            ordemShuffle.add(i);
        }

        Collections.shuffle(ordemShuffle, new Random());

        if (musicaAtualIndex != -1) {
            ordemShuffle.remove((Integer) musicaAtualIndex);
            ordemShuffle.add(0, musicaAtualIndex);
            indiceShuffleAtual = 0;
        } else {
            indiceShuffleAtual = -1;
        }
    }

    private void tocarMusica(int index) {
        if (estaPreparando) {
            return;
        }

        try {
            estaPreparando = true;
            view.atualizarBotaoPlay(false);
            view.pararAnimacaoCapa();

            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.reset();

            String caminho = musicas.get(index).getCaminho();
            mediaPlayer.setDataSource(caminho);
            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(mp -> {
                estaPreparando = false;
                mp.start();
                estaTocando = true;

                musicaAtualIndex = index;
                Musica musicaAtual = musicas.get(index);

                view.atualizarInfoMusica(musicaAtual.getTitulo(), musicaAtual.getArtista());
                view.atualizarBotaoPlay(true);
                view.iniciarAnimacaoCapa();
                seekBarHandler.post(atualizarSeekBar);

                view.mostrarMensagem("Tocando: " + musicaAtual.getTitulo());
            });

        } catch (IOException e) {
            e.printStackTrace();
            estaPreparando = false;
            view.mostrarMensagem("Erro ao carregar música: " + e.getMessage());
        } catch (IllegalStateException e) {
            e.printStackTrace();
            estaPreparando = false;
            view.mostrarMensagem("Erro de estado do player");
            recriarMediaPlayer();
        }
    }

    private void recriarMediaPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = new MediaPlayer();
        configurarMediaPlayer();
    }

    @Override
    public void seekPara(int posicao) {
        if (mediaPlayer != null && !estaPreparando) {
            try {
                mediaPlayer.seekTo(posicao);
            } catch (IllegalStateException e) {
                // Ignora erro de seek em estado inválido
            }
        }
    }

    private String formatarTempo(long milissegundos) {
        long minutos = (milissegundos / 1000) / 60;
        long segundos = (milissegundos / 1000) % 60;
        return String.format("%d:%02d", minutos, segundos);
    }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        seekBarHandler.removeCallbacks(atualizarSeekBar);
    }
}