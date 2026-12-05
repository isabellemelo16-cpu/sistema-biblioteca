package modelo;

import excecao.DadosInvalidosException;
import java.time.Year;

public class Livro implements Pesquisavel {

    // Encapsulamento: atributos privados
    private int codigo;
    private String titulo;
    private String autor;
    private int ano;
    private boolean disponivel = true;

    public Livro(int codigo, String titulo, String autor, int ano)
            throws DadosInvalidosException {
        this.codigo = codigo;
        setTitulo(titulo);
        setAutor(autor);
        setAno(ano);
    }

    public int getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    // Os setters validam os dados antes de guardar
    public void setTitulo(String titulo) throws DadosInvalidosException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new DadosInvalidosException("O título é obrigatório.");
        }
        this.titulo = titulo.trim();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) throws DadosInvalidosException {
        if (autor == null || autor.trim().isEmpty()) {
            throw new DadosInvalidosException("O autor é obrigatório.");
        }
        this.autor = autor.trim();
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) throws DadosInvalidosException {
        int anoAtual = Year.now().getValue();
        if (ano < 1000 || ano > anoAtual) {
            throw new DadosInvalidosException(
                    "O ano deve estar entre 1000 e " + anoAtual + ".");
        }
        this.ano = ano;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    @Override
    public boolean corresponde(String termo) {
        String t = termo.toLowerCase();
        return titulo.toLowerCase().contains(t)
                || autor.toLowerCase().contains(t);
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}