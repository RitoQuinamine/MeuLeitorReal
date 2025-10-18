package com.example.meuleitorreal;

public class Musica {
    private String titulo;
    private String artista;
    private String caminho;
    private long duracao;

    public Musica(String titulo, String artista, String caminho, long duracao) {
        this.titulo = titulo;
        this.artista = artista;
        this.caminho = caminho;
        this.duracao = duracao;
    }

    public String getTitulo() { return titulo; }
    public String getArtista() { return artista; }
    public String getCaminho() { return caminho; }
    public long getDuracao() { return duracao; }
}