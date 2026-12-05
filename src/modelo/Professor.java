package modelo;

import excecao.DadosInvalidosException;

public class Professor extends Leitor {

    public Professor(int id, String nome, String cpf, String telefone)
            throws DadosInvalidosException {
        super(id, nome, cpf, telefone);
    }

    @Override
    public int getPrazoDias() {
        return 15;
    }

    @Override
    public double getMultaPorDia() {
        return 0.50;
    }

    @Override
    public String getTipo() {
        return "Professor";
    }
}