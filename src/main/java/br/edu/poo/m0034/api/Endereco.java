package br.edu.poo.m0034.api;

public class Endereco {

    private String cep;
    private String logradouro;
    private String bairro;
    private String localidade; // nome da cidade na ViaCEP
    private String uf;
    private boolean erro;      // a ViaCEP manda erro=true quando o CEP não existe

    public String getCep() {
        return cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getBairro() {
        return bairro;
    }

    public String getLocalidade() {
        return localidade;
    }

    public String getUf() {
        return uf;
    }

    public boolean isErro() {
        return erro;
    }
}