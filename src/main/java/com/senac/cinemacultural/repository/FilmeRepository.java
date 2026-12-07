package com.senac.cinemacultural.repository;

import com.senac.cinemacultural.model.Analise;
import com.senac.cinemacultural.model.Filme;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class FilmeRepository {
    private static final String CONSULTA = """
            SELECT f.id, f.titulo, f.sinopse, g.nome, f.ano_lancamento,
                   a.id AS analise_id, a.comentario, a.nota
            FROM filmes f
            JOIN generos g ON g.id = f.genero_id
            LEFT JOIN analises a ON a.filme_id = f.id
            """;

    public List<String> listarGeneros() throws SQLException {
        try (var conexao = Conexao.abrir();
                var comando = conexao.prepareStatement("SELECT nome FROM generos ORDER BY nome");
                var dados = comando.executeQuery()) {
            List<String> generos = new ArrayList<>();
            while (dados.next()) {
                generos.add(dados.getString("nome"));
            }
            return generos;
        }
    }

    public List<Filme> pesquisar(String termo) throws SQLException {
        String padrao = "%" + termo.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return consultar("""
                WHERE f.titulo COLLATE utf8mb4_0900_ai_ci LIKE ? ESCAPE '!'
                   OR g.nome COLLATE utf8mb4_0900_ai_ci LIKE ? ESCAPE '!'
                """, padrao, padrao);
    }

    public Optional<Filme> buscarPorId(long id) throws SQLException {
        return consultar("WHERE f.id = ?", id).stream().findFirst();
    }

    private List<Filme> consultar(String filtro, Object... parametros) throws SQLException {
        Map<Long, Filme> filmes = new LinkedHashMap<>();
        try (var conexao = Conexao.abrir();
                var comando = conexao.prepareStatement(CONSULTA + filtro + " ORDER BY f.id, a.id")) {
            for (int indice = 0; indice < parametros.length; indice++) {
                comando.setObject(indice + 1, parametros[indice]);
            }
            try (var dados = comando.executeQuery()) {
                while (dados.next()) {
                    long id = dados.getLong("id");
                    Filme filme = filmes.get(id);
                    if (filme == null) {
                        filme = new Filme(id, dados.getString("titulo"), dados.getString("sinopse"),
                                dados.getString("nome"), dados.getInt("ano_lancamento"));
                        filmes.put(id, filme);
                    }
                    long analiseId = dados.getLong("analise_id");
                    if (!dados.wasNull()) {
                        filme.adicionarAnalise(new Analise(analiseId, filme,
                                dados.getString("comentario"), dados.getInt("nota")));
                    }
                }
            }
        }
        return new ArrayList<>(filmes.values());
    }

    public Filme inserir(Filme filme) throws SQLException {
        String sql = """
                INSERT INTO filmes (titulo, sinopse, ano_lancamento, genero_id)
                VALUES (?, ?, ?, (SELECT id FROM generos WHERE nome = ?))
                """;
        try (var conexao = Conexao.abrir();
                var comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(comando, filme);
            comando.executeUpdate();
            try (var chaves = comando.getGeneratedKeys()) {
                if (!chaves.next()) {
                    throw new SQLException("O MySQL não retornou o identificador do filme.");
                }
                filme.setId(chaves.getLong(1));
                return filme;
            }
        }
    }

    public boolean atualizar(Filme filme) throws SQLException {
        String sql = """
                UPDATE filmes SET titulo = ?, sinopse = ?, ano_lancamento = ?,
                    genero_id = (SELECT id FROM generos WHERE nome = ?)
                WHERE id = ?
                """;
        try (var conexao = Conexao.abrir(); var comando = conexao.prepareStatement(sql)) {
            preencher(comando, filme);
            comando.setLong(5, filme.getId());
            return comando.executeUpdate() == 1;
        }
    }

    public boolean excluir(long id) throws SQLException {
        try (var conexao = Conexao.abrir();
                var comando = conexao.prepareStatement("DELETE FROM filmes WHERE id = ?")) {
            comando.setLong(1, id);
            return comando.executeUpdate() == 1;
        }
    }

    private static void preencher(PreparedStatement comando, Filme filme) throws SQLException {
        comando.setString(1, filme.getTitulo());
        comando.setString(2, filme.getSinopse());
        comando.setInt(3, filme.getAnoLancamento());
        comando.setString(4, filme.getGenero());
    }
}
