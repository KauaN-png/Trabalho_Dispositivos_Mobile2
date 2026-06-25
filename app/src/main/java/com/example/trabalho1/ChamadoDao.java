package com.example.trabalho1;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ChamadoDao {
    @Insert
    void insert(Chamado chamado);

    @Update
    void update(Chamado chamado);

    @Delete
    void delete(Chamado chamado);

    @Query("SELECT * FROM chamados ORDER BY id DESC")
    List<Chamado> getAll();

    @Query("SELECT * FROM chamados WHERE status = :status ORDER BY id DESC")
    List<Chamado> getByStatus(String status);

    @Query("SELECT * FROM chamados WHERE dataCadastro = :data ORDER BY id DESC")
    List<Chamado> getByData(String data);

    @Query("SELECT * FROM chamados WHERE id = :id LIMIT 1")
    Chamado getById(int id);

    @Query("SELECT * FROM chamados WHERE parse_object_id = :parseObjectId LIMIT 1")
    Chamado getByParseObjectId(String parseObjectId);

    @Query("UPDATE chamados SET parse_object_id = :parseObjectId WHERE id = :localId")
    void updateParseObjectId(int localId, String parseObjectId);

    @Query("SELECT COUNT(*) FROM chamados")
    int getTotalCount();

    @Query("SELECT COUNT(*) FROM chamados WHERE status = :status")
    int getCountByStatus(String status);
}
