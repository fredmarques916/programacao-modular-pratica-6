package org.example;

public class Fornecedor {
    private int codigo;
    private String nome;
    private String cnpj;
    private String telefone;
    private String email;

    public Fornecedor(int codigo, String nome, String cnpj, String telefone, String email) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("O código do fornecedor deve ser positivo.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do fornecedor não pode ser vazio.");
        }
        if (cnpj == null || cnpj.isBlank()) {
            throw new IllegalArgumentException("O CNPJ do fornecedor não pode ser vazio.");
        }

        this.codigo = codigo;
        this.nome = nome.trim();
        this.cnpj = cnpj.trim();
        this.telefone = telefone == null ? "" : telefone.trim();
        this.email = email == null ? "" : email.trim();
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("O código do fornecedor deve ser positivo.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do fornecedor não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            throw new IllegalArgumentException("O CNPJ do fornecedor não pode ser vazio.");
        }
        this.cnpj = cnpj.trim();
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone == null ? "" : telefone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? "" : email.trim();
    }

    @Override
    public String toString() {
        return String.format(
                "Fornecedor [Código: %d | Nome: %s | CNPJ: %s | Telefone: %s | E-mail: %s]",
                codigo,
                nome,
                cnpj,
                telefone.isEmpty() ? "N/A" : telefone,
                email.isEmpty() ? "N/A" : email
        );
    }
}
