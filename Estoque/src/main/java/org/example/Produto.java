package org.example;

import java.util.Locale;

public class Produto {
    private int codigo;
    private String nome;
    private String categoria;
    private int quantidade;
    private double preco;

    public Produto(int codigo, String nome, String categoria, int quantidade, double preco) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("O código do produto deve ser positivo.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio.");
        }
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("A categoria do produto não pode ser vazia.");
        }
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa.");
        }
        if (preco < 0) {
            throw new IllegalArgumentException("O preço do produto não pode ser negativo.");
        }

        this.codigo = codigo;
        this.nome = nome.trim();
        this.categoria = categoria.trim();
        this.quantidade = quantidade;
        this.preco = preco;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("O código do produto deve ser positivo.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("A categoria do produto não pode ser vazia.");
        }
        this.categoria = categoria.trim();
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa.");
        }
        this.quantidade = quantidade;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        if (preco < 0) {
            throw new IllegalArgumentException("O preço do produto não pode ser negativo.");
        }
        this.preco = preco;
    }

    @Override
    public String toString() {
        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "Produto [Código: %d | Nome: %s | Categoria: %s | Quantidade: %d | Preço: R$ %.2f]",
                codigo, nome, categoria, quantidade, preco
        );
    }
}
