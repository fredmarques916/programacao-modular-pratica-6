package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class GeradorProdutos {
    private static final String[][] MODELOS_PRODUTOS = {
            {"Notebook Dell Inspiron", "Informática", "3", "3899.90"},
            {"Mouse Gamer RGB", "Periféricos", "25", "189.90"},
            {"Teclado Mecânico", "Periféricos", "12", "349.50"},
            {"Monitor Ultrawide 29\"", "Eletrônicos", "9", "1499.00"},
            {"Cadeira Ergonômica", "Móveis", "2", "1290.00"},
            {"Headset Wireless", "Acessórios", "18", "429.90"},
            {"SSD NVMe 1TB", "Informática", "30", "459.00"},
            {"Smartphone 5G 256GB", "Eletrônicos", "1", "2799.00"},
            {"Webcam Full HD", "Periféricos", "3", "279.90"},
            {"Mesa de Escritório", "Móveis", "7", "1150.00"},
            {"Hub USB-C 7 em 1", "Acessórios", "40", "149.90"},
            {"Impressora Multifuncional", "Informática", "6", "1080.00"}
    };

    private GeradorProdutos() {
    }

    public static Supplier<Produto> criarSupplier() {
        AtomicInteger sequenciaCodigo = new AtomicInteger(1);
        return criarSupplier(sequenciaCodigo::getAndIncrement);
    }

    public static Supplier<Produto> criarSupplier(IntSupplier proximoCodigo) {
        AtomicInteger indiceModelo = new AtomicInteger(0);
        Random random = new Random();

        return () -> {
            int codigo = proximoCodigo.getAsInt();
            int indiceAtual = indiceModelo.getAndIncrement();

            if (indiceAtual < MODELOS_PRODUTOS.length) {
                String[] modelo = MODELOS_PRODUTOS[indiceAtual];
                String nome = modelo[0];
                String categoria = modelo[1];
                int quantidade = Integer.parseInt(modelo[2]);
                double preco = Double.parseDouble(modelo[3]);
                return new Produto(codigo, nome, categoria, quantidade, preco);
            }

            String[] base = MODELOS_PRODUTOS[random.nextInt(MODELOS_PRODUTOS.length)];
            int lote = (indiceAtual / MODELOS_PRODUTOS.length) + 1;
            String nome = base[0] + " (Lote " + lote + ")";
            String categoria = base[1];
            int quantidade = random.nextInt(40) + 1;
            double fatorVariacao = 0.85 + (random.nextDouble() * 0.30);
            double preco = Math.round(Double.parseDouble(base[3]) * fatorVariacao * 100.0) / 100.0;

            return new Produto(codigo, nome, categoria, quantidade, preco);
        };
    }

    public static List<Produto> gerarProdutos(Supplier<Produto> gerador, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de produtos a gerar deve ser maior que zero.");
        }
        List<Produto> gerados = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            gerados.add(gerador.get());
        }
        return gerados;
    }
}
