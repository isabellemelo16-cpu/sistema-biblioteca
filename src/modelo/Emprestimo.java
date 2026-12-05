package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {

    private int id;
    private Leitor leitor;
    private Livro livro;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao; // null enquanto não devolvido

    public Emprestimo(int id, Leitor leitor, Livro livro) {
        this.id = id;
        this.leitor = leitor;
        this.livro = livro;
        this.dataEmprestimo = LocalDate.now();
        // O prazo depende do tipo de leitor (polimorfismo)
        this.dataPrevista = dataEmprestimo.plusDays(leitor.getPrazoDias());
    }

    public int getId() {
        return id;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public Livro getLivro() {
        return livro;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public boolean isAtivo() {
        return dataDevolucao == null;
    }

    public void devolver() {
        this.dataDevolucao = LocalDate.now();
    }

    public int getDiasAtraso() {
        LocalDate referencia = (dataDevolucao == null) ? LocalDate.now() : dataDevolucao;
        long dias = ChronoUnit.DAYS.between(dataPrevista, referencia);
        return dias > 0 ? (int) dias : 0;
    }

    public double getMulta() {
        return leitor.calcularMulta(getDiasAtraso());
    }
}