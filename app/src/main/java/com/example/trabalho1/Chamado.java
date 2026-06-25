package com.example.trabalho1;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "chamados")
public class Chamado {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String titulo;

    @NonNull
    private String dataCadastro;

    @NonNull
    private String descricao;

    @NonNull
    private String local;

    @NonNull
    private String tipo;

    @NonNull
    private String status;

    @Nullable
    private String solucao;

    @Nullable
    private String imagePath;

    /**
     * ID do objeto no Parse (Back4App), usado para sincronização confiável.
     * Armazenado localmente após o primeiro saveInBackground com sucesso.
     */
    @Nullable
    @ColumnInfo(name = "parse_object_id")
    private String parseObjectId;

    public Chamado(@NonNull String titulo, @NonNull String dataCadastro,
                   @NonNull String descricao, @NonNull String local,
                   @NonNull String tipo) {
        this.titulo = titulo;
        this.dataCadastro = dataCadastro;
        this.descricao = descricao;
        this.local = local;
        this.tipo = tipo;
        this.status = StatusConstants.ABERTO;
        this.solucao = "";
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getTitulo() { return titulo; }
    public void setTitulo(@NonNull String titulo) { this.titulo = titulo; }

    @NonNull
    public String getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(@NonNull String dataCadastro) { this.dataCadastro = dataCadastro; }

    @NonNull
    public String getDescricao() { return descricao; }
    public void setDescricao(@NonNull String descricao) { this.descricao = descricao; }

    @NonNull
    public String getLocal() { return local; }
    public void setLocal(@NonNull String local) { this.local = local; }

    @NonNull
    public String getTipo() { return tipo; }
    public void setTipo(@NonNull String tipo) { this.tipo = tipo; }

    @NonNull
    public String getStatus() { return status; }
    public void setStatus(@NonNull String status) { this.status = status; }

    @Nullable
    public String getSolucao() { return solucao; }
    public void setSolucao(@Nullable String solucao) { this.solucao = solucao; }

    @Nullable
    public String getImagePath() { return imagePath; }
    public void setImagePath(@Nullable String imagePath) { this.imagePath = imagePath; }

    @Nullable
    public String getParseObjectId() { return parseObjectId; }
    public void setParseObjectId(@Nullable String parseObjectId) { this.parseObjectId = parseObjectId; }
}
