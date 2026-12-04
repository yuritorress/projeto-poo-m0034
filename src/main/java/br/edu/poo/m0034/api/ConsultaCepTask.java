package br.edu.poo.m0034.api;

import br.edu.poo.m0034.util.ValidacaoException;

// Runnable = "tarefa" que uma Thread pode executar
public class ConsultaCepTask implements Runnable {

    private final String cep;
    private final ViaCepClient cliente = new ViaCepClient();

    // volatile: garante que a thread principal enxerga o valor que a outra gravou
    private volatile Endereco endereco;
    private volatile ValidacaoException erro;

    public ConsultaCepTask(String cep) {
        this.cep = cep;
    }

    @Override
    public void run() {
        try {
            endereco = cliente.buscar(cep);
        } catch (ValidacaoException e) {
            erro = e;
        }
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public ValidacaoException getErro() {
        return erro;
    }
}