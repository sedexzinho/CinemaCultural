package com.senac.cinemacultural;

import com.senac.cinemacultural.model.Analise;
import com.senac.cinemacultural.model.Filme;
import com.senac.cinemacultural.repository.AnaliseRepository;
import com.senac.cinemacultural.repository.FilmeRepository;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;

public final class Catalogo {
    public static final int ANO_MINIMO = 1888;
    public static final int LIMITE_TITULO = 120;
    public static final int LIMITE_SINOPSE = 1500;
    public static final int LIMITE_ANALISE = 2000;

    public enum Campo {
        TITULO, SINOPSE, GENERO, ANO, ANALISE, NOTA
    }

    public static final class Validacao extends IllegalArgumentException {
        private final Campo campo;

        private Validacao(Campo campo, String mensagem) {
            super(mensagem);
            this.campo = campo;
        }

        public Campo campo() {
            return campo;
        }
    }

    public static final class RegistroAusente extends IllegalStateException {
        private RegistroAusente(String mensagem) {
            super(mensagem);
        }
    }

    private final FilmeRepository filmes = new FilmeRepository();
    private final AnaliseRepository analises = new AnaliseRepository();

    public List<String> listarGeneros() throws SQLException {
        return filmes.listarGeneros();
    }

    public List<Filme> pesquisar(String busca) throws SQLException {
        return filmes.pesquisar(busca.strip());
    }

    public Filme detalhes(long id) throws SQLException {
        return filmes.buscarPorId(id).orElseThrow(() -> new RegistroAusente("Filme não encontrado."));
    }

    public Filme salvar(Long id, String titulo, String sinopse, String genero, String anoTexto)
            throws SQLException {
        String tituloValidado = validarTexto(titulo, Campo.TITULO, "Informe o título.", LIMITE_TITULO);
        String sinopseValidada = validarTexto(sinopse, Campo.SINOPSE, "Informe a sinopse.", LIMITE_SINOPSE);
        if (genero == null || genero.isBlank()) {
            throw new Validacao(Campo.GENERO, "Selecione um gênero.");
        }

        int anoAtual = Year.now().getValue();
        String erroAno = "Informe um ano inteiro entre " + ANO_MINIMO + " e " + anoAtual + ".";
        int ano;
        try {
            ano = Integer.parseInt(anoTexto == null ? "" : anoTexto.strip());
        } catch (NumberFormatException ex) {
            throw new Validacao(Campo.ANO, erroAno);
        }
        if (ano < ANO_MINIMO || ano > anoAtual) {
            throw new Validacao(Campo.ANO, erroAno);
        }
        if (!filmes.listarGeneros().contains(genero)) {
            throw new Validacao(Campo.GENERO, "Selecione um gênero disponível.");
        }
        Filme filme = new Filme(id, tituloValidado, sinopseValidada, genero, ano);
        if (id == null) {
            return filmes.inserir(filme);
        }
        exigirRegistro(filmes.atualizar(filme), "Filme não encontrado.");
        return filme;
    }

    public void excluirFilme(long id) throws SQLException {
        exigirRegistro(filmes.excluir(id), "Filme não encontrado.");
    }

    public void salvarAnalise(Filme filme, Analise analise, String texto, Integer nota) throws SQLException {
        String comentario = validarTexto(texto, Campo.ANALISE, "Escreva sua análise.", LIMITE_ANALISE);
        if (nota == null || nota < 0 || nota > 10) {
            throw new Validacao(Campo.NOTA, "Selecione uma nota inteira de 0 a 10.");
        }
        if (analise == null) {
            try {
                analises.inserir(filme.getId(), comentario, nota);
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1452) {
                    throw new RegistroAusente("Filme não encontrado.");
                }
                throw ex;
            }
            return;
        }
        exigirRegistro(analises.atualizar(filme.getId(), analise.getId(), comentario, nota),
                "Análise não encontrada.");
    }

    public void excluirAnalise(Filme filme, Analise analise) throws SQLException {
        exigirRegistro(analises.excluir(filme.getId(), analise.getId()), "Análise não encontrada.");
    }

    private static void exigirRegistro(boolean encontrado, String mensagem) {
        if (!encontrado) {
            throw new RegistroAusente(mensagem);
        }
    }

    private static String validarTexto(String texto, Campo campo, String obrigatorio, int limite) {
        if (texto == null || texto.isBlank()) {
            throw new Validacao(campo, obrigatorio);
        }
        String valor = texto.strip();
        if (valor.codePointCount(0, valor.length()) > limite) {
            throw new Validacao(campo, "Use até " + limite + " caracteres neste campo.");
        }
        return valor;
    }
}
