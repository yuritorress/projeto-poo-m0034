package br.edu.poo.m0034.model;

import br.edu.poo.m0034.util.ValidacaoException;
import java.io.Serializable;

public abstract class Entidade implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Cada entidade define as suas próprias regras de validação
    public abstract void validar() throws ValidacaoException;
}