package com.example.trabalho1;

/**
 * Constantes centralizadas para os status dos chamados.
 * Usar estas constantes em vez de strings literais evita
 * inconsistências quando os valores precisam ser alterados.
 */
public final class StatusConstants {
    public static final String ABERTO = "Aberto";
    public static final String EM_ANDAMENTO = "Em andamento";
    public static final String CONCLUIDO = "Concluído";
    public static final String FILTRO_TODOS = "Todos";

    private StatusConstants() {
        // previne instanciação
    }
}
