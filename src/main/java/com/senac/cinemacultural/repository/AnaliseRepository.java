package com.senac.cinemacultural.repository;

import java.sql.SQLException;

public final class AnaliseRepository {
    public void inserir(long filmeId, String comentario, int nota) throws SQLException {
        String sql = "INSERT INTO analises (filme_id, comentario, nota) VALUES (?, ?, ?)";
        try (var conexao = Conexao.abrir(); var comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, filmeId);
            comando.setString(2, comentario);
            comando.setInt(3, nota);
            comando.executeUpdate();
        }
    }

    public boolean atualizar(long filmeId, long id, String comentario, int nota) throws SQLException {
        String sql = "UPDATE analises SET comentario = ?, nota = ? WHERE filme_id = ? AND id = ?";
        try (var conexao = Conexao.abrir(); var comando = conexao.prepareStatement(sql)) {
            comando.setString(1, comentario);
            comando.setInt(2, nota);
            comando.setLong(3, filmeId);
            comando.setLong(4, id);
            return comando.executeUpdate() == 1;
        }
    }

    public boolean excluir(long filmeId, long id) throws SQLException {
        String sql = "DELETE FROM analises WHERE filme_id = ? AND id = ?";
        try (var conexao = Conexao.abrir(); var comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, filmeId);
            comando.setLong(2, id);
            return comando.executeUpdate() == 1;
        }
    }
}
