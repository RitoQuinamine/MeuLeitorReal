package com.example.meuleitorreal.view.contract;

import com.example.meuleitorreal.Musica;
import java.util.List;

public interface MusicContract {
    interface View {
        void atualizarInfoMusica(String titulo, String artista);
        void atualizarBotaoPlay(boolean estaTocando);
        void atualizarSeekBar(int progresso, int maximo);
        void atualizarTempo(String tempoAtual, String tempoTotal);
        void atualizarBotaoShuffle(boolean ativo);
        void atualizarBotaoRepeat(boolean ativo);
        void mostrarMensagem(String mensagem);
        void atualizarListaMusicas(List<Musica> musicas);
        void iniciarAnimacaoCapa();
        void pararAnimacaoCapa();
        void mostrarResultadoBusca(List<Musica> resultados); // NOVO MÉTODO
    }

    interface Presenter {
        void carregarMusicas();
        void playPause();
        void proxima();
        void anterior();
        void seekPara(int posicao);
        void toggleShuffle();
        void toggleRepeat();
        void onDestroy();
        void selecionarMusica(int position);
        List<Musica> getMusicas();
        void buscarMusicas(String query); // NOVO MÉTODO
        void limparBusca(); // NOVO MÉTODO
    }
}