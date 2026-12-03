package br.edu.poo.m0034.model;

import br.edu.poo.m0034.util.ValidacaoException;

public class Cliente extends Entidade {

    private static final long serialVersionUID = 1L;

    private String nome;
    private String telefone;
    private String email;
    private String cep;
    private String logradouro;
    private String bairro;
    private String cidade;
    private String uf;

    public Cliente() {
    }

    public Cliente(String nome, String telefone, String email, String cep) {
        setNome(nome);
        setTelefone(telefone);
        setEmail(email);
        setCep(cep);
    }

    @Override
    public void validar() throws ValidacaoException {
        if (nome == null || nome.trim().length() < 3) {
            throw new ValidacaoException("Nome é obrigatório (mínimo 3 letras).");
        }
        if (telefone == null || !telefone.matches("\\d{10,11}")) {
            throw new ValidacaoException("Telefone deve ter 10 ou 11 números (com DDD).");
        }
        if (email == null || !email.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidacaoException("E-mail inválido.");
        }
        if (cep == null || !cep.matches("\\d{8}")) {
            throw new ValidacaoException("CEP deve ter 8 números.");
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public String getTelefone() {
        return telefone;
    }

    // Guarda só os números, mesmo que o usuário digite (81) 99999-9999
    public void setTelefone(String telefone) {
        this.telefone = telefone == null ? null : telefone.replaceAll("\\D", "");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    public String getCep() {
        return cep;
    }

    // Guarda só os números, mesmo que o usuário digite 50000-000
    public void setCep(String cep) {
        this.cep = cep == null ? null : cep.replaceAll("\\D", "");
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    @Override
    public String toString() {
        return "Cliente #" + getId() + " | " + nome + " | " + telefone + " | " + email
                + " | " + logradouro + ", " + bairro + " - " + cidade + "/" + uf
                + " (CEP " + cep + ")";
    }
}
