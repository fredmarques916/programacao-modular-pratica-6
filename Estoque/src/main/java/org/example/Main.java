package org.example;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Main {
    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    private final Scanner scanner;
    private final Repositorio<Produto> repositorioProdutos;
    private final Repositorio<Fornecedor> repositorioFornecedores;
    private final AtomicInteger sequenciaCodigoProduto;
    private final Supplier<Produto> geradorProdutos;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.repositorioProdutos = new Repositorio<>();
        this.repositorioFornecedores = new Repositorio<>();
        this.sequenciaCodigoProduto = new AtomicInteger(1);
        this.geradorProdutos = GeradorProdutos.criarSupplier(this::obterProximoCodigoProdutoLivre);
    }

    public static void main(String[] args) {
        new Main().executar();
    }

    public void executar() {
        int opcao;
        do {
            exibirMenuPrincipal();
            opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarProduto();
                case 2 -> listarProdutos();
                case 3 -> buscarProdutosPorCriterio();
                case 4 -> ordenarProdutos();
                case 5 -> aplicarAcaoSobreProdutos();
                case 6 -> transformarProduto();
                case 7 -> gerarProdutosAutomaticamente();
                case 8 -> cadastrarFornecedor();
                case 9 -> listarFornecedores();
                case 0 -> System.out.println("\nEncerrando o Sistema de Controle de Estoque. Até logo!");
                default -> System.out.println("\nOpção inválida. Tente novamente.");
            }
        } while (opcao != 0);

        scanner.close();
    }

    private void exibirMenuPrincipal() {
        System.out.println("\n==================================================");
        System.out.println("     SISTEMA GENÉRICO DE CONTROLE DE ESTOQUE      ");
        System.out.println("==================================================");
        System.out.println("1 - Cadastrar produto");
        System.out.println("2 - Listar produtos");
        System.out.println("3 - Buscar produtos por critério");
        System.out.println("4 - Ordenar produtos");
        System.out.println("5 - Aplicar ação sobre os produtos");
        System.out.println("6 - Transformar produto");
        System.out.println("7 - Gerar produtos automaticamente");
        System.out.println("8 - Cadastrar fornecedor");
        System.out.println("9 - Listar fornecedores");
        System.out.println("0 - Encerrar");
        System.out.println("==================================================");
    }

    private void cadastrarProduto() {
        System.out.println("\n--- Cadastrar Produto ---");
        int codigo = lerInteiroPositivo("Código do produto: ");
        if (existeProdutoComCodigo(codigo)) {
            System.out.println("Já existe um produto cadastrado com o código " + codigo + ".");
            return;
        }

        String nome = lerTextoObrigatorio("Nome do produto: ");
        String categoria = lerTextoObrigatorio("Categoria do produto: ");
        int quantidade = lerInteiroNaoNegativo("Quantidade em estoque: ");
        double preco = lerDoubleNaoNegativo("Preço (R$): ");

        try {
            Produto produto = new Produto(codigo, nome, categoria, quantidade, preco);
            repositorioProdutos.adicionar(produto);
            System.out.println("Produto cadastrado com sucesso: " + produto);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar produto: " + e.getMessage());
        }
    }

    private void listarProdutos() {
        System.out.println("\n--- Lista de Produtos ---");
        List<Produto> produtos = repositorioProdutos.listar();
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }

        for (int i = 0; i < produtos.size(); i++) {
            System.out.printf("[%d] %s%n", i, produtos.get(i));
        }
    }

    private void buscarProdutosPorCriterio() {
        if (repositorioProdutos.estaVazio()) {
            System.out.println("\nNenhum produto cadastrado para buscar.");
            return;
        }

        System.out.println("\n--- Buscar Produtos por Critério ---");
        System.out.println("1 - Produtos com quantidade inferior a 5 unidades");
        System.out.println("2 - Produtos com preço superior a R$ 1.000,00");
        System.out.println("3 - Produtos pertencentes a uma categoria específica");
        System.out.println("4 - Produtos cujo nome contém um termo");
        int opcao = lerInteiro("Escolha o critério de busca: ");

        Predicate<Produto> criterio;
        switch (opcao) {
            case 1 -> criterio = p -> p.getQuantidade() < 5;
            case 2 -> criterio = p -> p.getPreco() > 1000.0;
            case 3 -> {
                String categoria = lerTextoObrigatorio("Informe a categoria desejada: ");
                criterio = p -> p.getCategoria().equalsIgnoreCase(categoria);
            }
            case 4 -> {
                String termo = lerTextoObrigatorio("Informe o termo para busca no nome: ");
                criterio = p -> p.getNome().toLowerCase(LOCALE_BR).contains(termo.toLowerCase(LOCALE_BR));
            }
            default -> {
                System.out.println("Critério inválido.");
                return;
            }
        }

        List<Produto> encontrados = repositorioProdutos.buscar(criterio);
        if (encontrados.isEmpty()) {
            System.out.println("Nenhum produto encontrado para o critério informado.");
            return;
        }

        System.out.println("\nProdutos encontrados (" + encontrados.size() + "):");
        encontrados.forEach(p -> System.out.println(" - " + p));
    }

    private void ordenarProdutos() {
        if (repositorioProdutos.estaVazio()) {
            System.out.println("\nNenhum produto cadastrado para ordenar.");
            return;
        }

        System.out.println("\n--- Ordenar Produtos ---");
        System.out.println("1 - Ordenar por nome");
        System.out.println("2 - Ordenar por preço");
        System.out.println("3 - Ordenar por quantidade");
        int opcao = lerInteiro("Escolha o critério de ordenação: ");

        Comparator<Produto> criterio;
        switch (opcao) {
            case 1 -> criterio = (p1, p2) -> p1.getNome().compareToIgnoreCase(p2.getNome());
            case 2 -> criterio = (p1, p2) -> Double.compare(p1.getPreco(), p2.getPreco());
            case 3 -> criterio = (p1, p2) -> Integer.compare(p1.getQuantidade(), p2.getQuantidade());
            default -> {
                System.out.println("Critério de ordenação inválido.");
                return;
            }
        }

        repositorioProdutos.ordenar(criterio);
        System.out.println("Produtos ordenados com sucesso!");
        listarProdutos();
    }

    private void aplicarAcaoSobreProdutos() {
        if (repositorioProdutos.estaVazio()) {
            System.out.println("\nNenhum produto cadastrado para aplicar ação.");
            return;
        }

        System.out.println("\n--- Aplicar Ação sobre os Produtos (Consumer) ---");
        System.out.println("1 - Exibir todos os produtos");
        System.out.println("2 - Aplicar desconto em todos os preços");
        System.out.println("3 - Atualizar a quantidade em estoque");
        int opcao = lerInteiro("Escolha a ação: ");

        switch (opcao) {
            case 1 -> {
                System.out.println("\nExibindo todos os produtos:");
                Consumer<Produto> exibir = p -> System.out.println(" - " + p);
                repositorioProdutos.paraCada(exibir);
            }
            case 2 -> {
                double percentual = lerDoubleNoIntervalo("Percentual de desconto (0 a 100%): ", 0.0, 100.0);
                Consumer<Produto> aplicarDesconto = p -> {
                    double novoPreco = p.getPreco() * (1.0 - (percentual / 100.0));
                    double precoArredondado = Math.round(novoPreco * 100.0) / 100.0;
                    p.setPreco(precoArredondado);
                };
                repositorioProdutos.paraCada(aplicarDesconto);
                System.out.printf(LOCALE_BR, "Desconto de %.2f%% aplicado a todos os produtos.%n", percentual);
                listarProdutos();
            }
            case 3 -> {
                System.out.println("1 - Somar/subtrair unidades de todos os produtos");
                System.out.println("2 - Definir nova quantidade fixa para todos os produtos");
                int modo = lerInteiro("Escolha o modo de atualização: ");

                if (modo == 1) {
                    int delta = lerInteiro("Informe a variação de unidades (ex: 5 ou -2): ");
                    Consumer<Produto> ajustarEstoque = p ->
                            p.setQuantidade(Math.max(0, p.getQuantidade() + delta));
                    repositorioProdutos.paraCada(ajustarEstoque);
                    System.out.println("Quantidade em estoque atualizada para todos os produtos.");
                    listarProdutos();
                } else if (modo == 2) {
                    int novaQuantidade = lerInteiroNaoNegativo("Informe a nova quantidade em estoque: ");
                    Consumer<Produto> definirEstoque = p -> p.setQuantidade(novaQuantidade);
                    repositorioProdutos.paraCada(definirEstoque);
                    System.out.println("Quantidade em estoque definida para todos os produtos.");
                    listarProdutos();
                } else {
                    System.out.println("Modo de atualização inválido.");
                }
            }
            default -> System.out.println("Ação inválida.");
        }
    }

    private void transformarProduto() {
        if (repositorioProdutos.estaVazio()) {
            System.out.println("\nNenhum produto cadastrado para transformar.");
            return;
        }

        listarProdutos();
        int indice = lerInteiro("\nInforme o índice do produto (0 a " + (repositorioProdutos.tamanho() - 1) + "): ");

        Produto produto;
        try {
            produto = repositorioProdutos.obter(indice);
        } catch (IndexOutOfBoundsException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.println("\n--- Transformar Produto (Function) ---");
        System.out.println("1 - Extrair preço do produto");
        System.out.println("2 - Extrair nome do produto");
        System.out.println("3 - Calcular valor total em estoque do produto");
        System.out.println("4 - Gerar etiqueta resumida");
        int opcao = lerInteiro("Escolha a transformação: ");

        switch (opcao) {
            case 1 -> {
                Function<Produto, Double> extrairPreco = p -> p.getPreco();
                Double preco = repositorioProdutos.transformar(produto, extrairPreco);
                System.out.printf(LOCALE_BR, "Preço do produto: R$ %.2f%n", preco);
            }
            case 2 -> {
                Function<Produto, String> extrairNome = p -> p.getNome();
                String nome = repositorioProdutos.transformar(produto, extrairNome);
                System.out.println("Nome do produto: " + nome);
            }
            case 3 -> {
                Function<Produto, Double> calcularValorTotal = p -> p.getPreco() * p.getQuantidade();
                Double valorTotal = repositorioProdutos.transformar(produto, calcularValorTotal);
                System.out.printf(LOCALE_BR, "Valor total em estoque: R$ %.2f%n", valorTotal);
            }
            case 4 -> {
                Function<Produto, String> gerarEtiqueta = p -> String.format(
                        LOCALE_BR, "[#%d] %s (%s) - R$ %.2f",
                        p.getCodigo(), p.getNome(), p.getCategoria(), p.getPreco()
                );
                String etiqueta = repositorioProdutos.transformar(produto, gerarEtiqueta);
                System.out.println("Etiqueta: " + etiqueta);
            }
            default -> System.out.println("Transformação inválida.");
        }
    }

    private void gerarProdutosAutomaticamente() {
        System.out.println("\n--- Gerar Produtos Automaticamente (Supplier) ---");
        System.out.print("Quantos produtos deseja gerar? (pressione Enter para 10): ");
        String entrada = scanner.nextLine().trim();

        int quantidade = 10;
        if (!entrada.isEmpty()) {
            try {
                quantidade = Integer.parseInt(entrada);
                if (quantidade <= 0) {
                    System.out.println("A quantidade deve ser maior que zero.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Informe um número inteiro positivo.");
                return;
            }
        }

        List<Produto> gerados = GeradorProdutos.gerarProdutos(geradorProdutos, quantidade);
        for (Produto produto : gerados) {
            repositorioProdutos.adicionar(produto);
        }

        System.out.println(quantidade + " produto(s) gerado(s) e adicionado(s) ao estoque:");
        gerados.forEach(p -> System.out.println(" + " + p));
    }

    private void cadastrarFornecedor() {
        System.out.println("\n--- Cadastrar Fornecedor ---");
        int codigo = lerInteiroPositivo("Código do fornecedor: ");
        if (existeFornecedorComCodigo(codigo)) {
            System.out.println("Já existe um fornecedor cadastrado com o código " + codigo + ".");
            return;
        }

        String nome = lerTextoObrigatorio("Nome do fornecedor: ");
        String cnpj = lerTextoObrigatorio("CNPJ: ");
        System.out.print("Telefone (opcional): ");
        String telefone = scanner.nextLine().trim();
        System.out.print("E-mail (opcional): ");
        String email = scanner.nextLine().trim();

        try {
            Fornecedor fornecedor = new Fornecedor(codigo, nome, cnpj, telefone, email);
            repositorioFornecedores.adicionar(fornecedor);
            System.out.println("Fornecedor cadastrado com sucesso: " + fornecedor);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar fornecedor: " + e.getMessage());
        }
    }

    private void listarFornecedores() {
        System.out.println("\n--- Lista de Fornecedores ---");
        if (repositorioFornecedores.estaVazio()) {
            System.out.println("Nenhum fornecedor cadastrado.");
            return;
        }

        repositorioFornecedores.paraCada(f -> System.out.println(" - " + f));
    }

    private int obterProximoCodigoProdutoLivre() {
        int codigo = sequenciaCodigoProduto.getAndIncrement();
        while (existeProdutoComCodigo(codigo)) {
            codigo = sequenciaCodigoProduto.getAndIncrement();
        }
        return codigo;
    }

    private boolean existeProdutoComCodigo(int codigo) {
        return !repositorioProdutos.buscar(p -> p.getCodigo() == codigo).isEmpty();
    }

    private boolean existeFornecedorComCodigo(int codigo) {
        return !repositorioFornecedores.buscar(f -> f.getCodigo() == codigo).isEmpty();
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }

    private int lerInteiroPositivo(String mensagem) {
        while (true) {
            int valor = lerInteiro(mensagem);
            if (valor > 0) {
                return valor;
            }
            System.out.println("O valor deve ser maior que zero.");
        }
    }

    private int lerInteiroNaoNegativo(String mensagem) {
        while (true) {
            int valor = lerInteiro(mensagem);
            if (valor >= 0) {
                return valor;
            }
            System.out.println("O valor não pode ser negativo.");
        }
    }

    private double lerDoubleNaoNegativo(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(linha);
                if (valor >= 0) {
                    return valor;
                }
                System.out.println("O valor não pode ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número válido (ex: 199.90).");
            }
        }
    }

    private double lerDoubleNoIntervalo(String mensagem, double minimo, double maximo) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(linha);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
                System.out.printf(LOCALE_BR, "Digite um valor entre %.2f e %.2f.%n", minimo, maximo);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número válido.");
            }
        }
    }

    private String lerTextoObrigatorio(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este campo não pode ficar vazio.");
        }
    }
}
