package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repositorio<T> {
    private final List<T> elementos;

    public Repositorio() {
        this.elementos = new ArrayList<>();
    }

    public void adicionar(T item) {
        Objects.requireNonNull(item, "O item não pode ser nulo.");
        elementos.add(item);
    }

    public List<T> listar() {
        return Collections.unmodifiableList(new ArrayList<>(elementos));
    }

    public T obter(int indice) {
        if (indice < 0 || indice >= elementos.size()) {
            throw new IndexOutOfBoundsException(
                    "Índice inválido: " + indice + ". Tamanho atual do repositório: " + elementos.size()
            );
        }
        return elementos.get(indice);
    }

    public List<T> buscar(Predicate<T> criterio) {
        Objects.requireNonNull(criterio, "O critério de busca não pode ser nulo.");
        List<T> resultado = new ArrayList<>();
        for (T item : elementos) {
            if (criterio.test(item)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    public void ordenar(Comparator<T> criterio) {
        Objects.requireNonNull(criterio, "O critério de ordenação não pode ser nulo.");
        elementos.sort(criterio);
    }

    public <R> R transformar(T item, Function<T, R> funcao) {
        Objects.requireNonNull(item, "O item a ser transformado não pode ser nulo.");
        Objects.requireNonNull(funcao, "A função de transformação não pode ser nula.");
        return funcao.apply(item);
    }

    public void paraCada(Consumer<T> acao) {
        Objects.requireNonNull(acao, "A ação não pode ser nula.");
        for (T item : elementos) {
            acao.accept(item);
        }
    }

    public int tamanho() {
        return elementos.size();
    }

    public boolean estaVazio() {
        return elementos.isEmpty();
    }
}
