package com.senac.cinemacultural.view;

import com.senac.cinemacultural.Catalogo;
import com.senac.cinemacultural.model.Analise;
import com.senac.cinemacultural.model.Filme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import java.sql.SQLException;
import java.time.Year;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import javax.swing.text.View;

public final class CinemaWindow extends JFrame {
    private static final Logger LOG = Logger.getLogger(CinemaWindow.class.getName());
    private static final Color FUNDO = new Color(0x0b1020);
    private static final Color PAINEL = new Color(0x121a2d);
    private static final Color TEXTO = new Color(0xf4f6fb);
    private static final Color SUAVE = new Color(0xa2aec3);
    private static final Color AZUL = new Color(0x8bb2ff);
    private static final Color BORDA = new Color(0x65748d);
    private static final Color ERRO = new Color(0xffb4b4);
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final int LARGURA_FORMULARIO = 680;

    private final Catalogo catalogo = new Catalogo();
    private final JPanel area = new JPanel(new BorderLayout());
    private final JButton menuCatalogo = botao("Catálogo", true, () -> mostrarCatalogo(""));
    private final JButton menuCadastro = botao("Cadastrar filme", false, this::mostrarCadastro);
    private String busca = "";
    private Timer temporizadorBusca;

    public CinemaWindow() {
        super("CinemaCultural — CineCultura");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1200, 760);
        setLocationRelativeTo(null);

        JPanel lateral = coluna(PAINEL);
        lateral.setPreferredSize(new Dimension(215, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(26, 18, 20, 18));
        inserir(lateral, rotulo("CineCultura", 25, true, TEXTO), 4);
        inserir(lateral, rotulo("CATÁLOGO DE FILMES", 12, false, SUAVE), 25);
        menuCatalogo.setMnemonic('C');
        menuCadastro.setMnemonic('F');
        inserir(lateral, menuCatalogo, 8);
        inserir(lateral, menuCadastro, 0);
        lateral.add(Box.createVerticalGlue());
        inserir(lateral, rotulo("Projeto Integrador • Etapa 4", 12, false, SUAVE), 0);

        add(lateral, BorderLayout.WEST);
        add(area, BorderLayout.CENTER);
        mostrarCatalogo("");
    }

    private void mostrarCatalogo(String aviso) {
        JPanel tela = tela(false);
        JPanel topo = barra(rotulo("Catálogo de filmes", 30, true, TEXTO),
                botao("+ Novo filme", true, this::mostrarCadastro));
        inserir(tela, topo, 8);
        inserir(tela, rotulo("Consulte os filmes e compartilhe suas avaliações.", 16, false, SUAVE), 18);
        JTextField pesquisa = new JTextField(busca, 23);
        campo(pesquisa);
        JPanel filtros = new JPanel(new BorderLayout(10, 0));
        filtros.setOpaque(false);
        JLabel legenda = rotulo("Buscar por título ou gênero", 14, true, TEXTO);
        legenda.setLabelFor(pesquisa);
        legenda.setDisplayedMnemonic('B');
        filtros.add(legenda, BorderLayout.WEST);
        filtros.add(pesquisa, BorderLayout.CENTER);
        filtros.add(botao("Limpar busca", false, () -> {
            pesquisa.setText("");
            pesquisa.requestFocusInWindow();
        }), BorderLayout.EAST);
        inserir(tela, filtros, 14);
        if (!aviso.isEmpty()) {
            inserir(tela, rotulo(aviso, 15, true, AZUL), 12);
        }
        JLabel total = rotulo("", 15, false, SUAVE);
        inserir(tela, total, 14);
        JPanel linhas = coluna(FUNDO);
        inserir(tela, linhas, 0);
        Runnable atualizar = () -> atualizarCatalogo(pesquisa.getText(), total, linhas);
        exibir(tela, pesquisa);
        temporizadorBusca = new Timer(250, evento -> atualizar.run());
        temporizadorBusca.setRepeats(false);
        observar(pesquisa, () -> {
            busca = pesquisa.getText();
            temporizadorBusca.restart();
        });
        pesquisa.addActionListener(evento -> {
            temporizadorBusca.stop();
            atualizar.run();
        });
        atualizar.run();
    }

    private void atualizarCatalogo(String consulta, JLabel total, JPanel linhas) {
        busca = consulta;
        linhas.removeAll();
        List<Filme> filmes;
        try {
            filmes = catalogo.pesquisar(consulta);
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Falha ao consultar o catálogo. SQLState: {0}", ex.getSQLState());
            total.setText("Catálogo indisponível. Verifique a conexão com o MySQL.");
            inserir(linhas, botao("Tentar novamente", false,
                    () -> atualizarCatalogo(consulta, total, linhas)), 0);
            linhas.revalidate();
            linhas.repaint();
            return;
        }
        int quantidade = filmes.size();
        total.setText(quantidade == 1 ? "1 filme exibido" : quantidade + " filmes exibidos");
        if (filmes.isEmpty()) {
            String mensagem = consulta.isBlank()
                    ? "O catálogo está vazio. Use Novo filme para começar."
                    : "Nenhum filme corresponde à sua busca.";
            inserir(linhas, rotulo(mensagem, 16, false, TEXTO), 0);
        }
        for (int inicio = 0; inicio < quantidade; inicio += 3) {
            JPanel linha = new JPanel(new GridLayout(1, 3, 14, 0));
            linha.setOpaque(false);
            for (int coluna = 0; coluna < 3; coluna++) {
                int indice = inicio + coluna;
                linha.add(indice < quantidade ? cartaoFilme(filmes.get(indice)) : Box.createGlue());
            }
            inserir(linhas, linha, 14);
        }
        linhas.revalidate();
        linhas.repaint();
    }

    private JPanel cartaoFilme(Filme filme) {
        JPanel cartao = cartao();
        JLabel capa = capa(130, 105);
        capa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        inserir(cartao, capa, 12);
        JTextArea titulo = textoLeitura(filme.getTitulo(), 18, true, false);
        titulo.setRows(2);
        JScrollPane tituloRolavel = rolagem(titulo);
        tituloRolavel.setPreferredSize(new Dimension(130, 55));
        tituloRolavel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        titulo.getAccessibleContext().setAccessibleName("Título do filme");
        inserir(cartao, tituloRolavel, 4);
        inserir(cartao, rotulo(metadados(filme), 14, false, SUAVE), 12);
        inserir(cartao, rotulo(media(filme), 15, true, TEXTO), 16);
        JButton detalhes = botao("Ver detalhes", false, () -> mostrarDetalhes(filme, ""));
        detalhes.getAccessibleContext().setAccessibleName("Ver detalhes de " + filme.getTitulo());
        inserir(cartao, detalhes, 0);
        return cartao;
    }

    private void mostrarCadastro() {
        mostrarFormularioFilme(null);
    }

    private void mostrarFormularioFilme(Filme filme) {
        List<String> generos;
        try {
            generos = catalogo.listarGeneros();
        } catch (SQLException ex) {
            mostrarErroBanco(ex);
            return;
        }
        if (generos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Execute o script de dados iniciais para carregar os gêneros.");
            return;
        }
        boolean editando = filme != null;
        JPanel tela = tela(!editando);
        inserir(tela, rotulo(editando ? "Editar filme" : "Cadastrar filme", 30, true, TEXTO), 8);
        inserir(tela, rotulo("Preencha todos os campos obrigatórios (*).", 16, false, SUAVE), 18);
        JPanel formulario = cartao();
        limitarFormulario(formulario);
        JTextField titulo = new JTextField();
        JTextArea sinopse = areaTexto(5);
        JComboBox<String> genero = new JComboBox<>();
        genero.addItem("Selecione um gênero");
        generos.forEach(genero::addItem);
        JTextField ano = new JTextField();
        if (editando) {
            titulo.setText(filme.getTitulo());
            sinopse.setText(filme.getSinopse());
            genero.setSelectedItem(filme.getGenero());
            ano.setText(filme.getAnoLancamento().toString());
        }
        campo(titulo);
        campo(sinopse);
        campo(genero);
        campo(ano);
        CampoFormulario tituloCampo = adicionarCampo(formulario, "Título *", 'T', titulo, titulo);
        CampoFormulario sinopseCampo = adicionarCampo(formulario, "Sinopse *", 'S', sinopse, rolagem(sinopse));
        CampoFormulario generoCampo = adicionarCampo(formulario, "Gênero *", 'G', genero, genero);
        CampoFormulario anoCampo = adicionarCampo(formulario, "Ano de lançamento *", 'A', ano, ano);
        inserir(formulario, rotulo("De 1888 até " + Year.now().getValue() + ".", 14, false, SUAVE), 12);
        Map<Catalogo.Campo, CampoFormulario> campos = Map.of(
                Catalogo.Campo.TITULO, tituloCampo, Catalogo.Campo.SINOPSE, sinopseCampo,
                Catalogo.Campo.GENERO, generoCampo, Catalogo.Campo.ANO, anoCampo);
        JButton salvar = botao("Salvar filme", true, () -> {
            String generoEscolhido = genero.getSelectedIndex() == 0 ? null : (String) genero.getSelectedItem();
            campos.values().forEach(CampoFormulario::limparErro);
            try {
                Filme salvo = catalogo.salvar(editando ? filme.getId() : null,
                        titulo.getText(), sinopse.getText(), generoEscolhido, ano.getText());
                if (editando) {
                    mostrarDetalhes(salvo, "Filme atualizado com sucesso.");
                } else {
                    busca = "";
                    mostrarCatalogo("Filme cadastrado com sucesso.");
                }
            } catch (Catalogo.Validacao ex) {
                campos.get(ex.campo()).mostrarErro(ex.getMessage());
            } catch (Catalogo.RegistroAusente ex) {
                registroAusente(ex);
            } catch (SQLException ex) {
                mostrarErroBanco(ex);
            }
        });
        Runnable cancelar = editando ? () -> mostrarDetalhes(filme, "") : () -> mostrarCatalogo("");
        inserir(formulario, acoes(botao("Cancelar", false, cancelar), salvar), 0);
        inserir(tela, formulario, 0);
        exibir(tela, titulo);
    }

    private void mostrarDetalhes(Filme referencia, String aviso) {
        Filme filme;
        try {
            filme = catalogo.detalhes(referencia.getId());
        } catch (Catalogo.RegistroAusente ex) {
            registroAusente(ex);
            return;
        } catch (SQLException ex) {
            mostrarErroBanco(ex);
            return;
        }
        JPanel tela = tela(false);
        JButton voltar = botao("‹ Voltar ao catálogo", false, () -> mostrarCatalogo(""));
        inserir(tela, barra(rotulo("Detalhes do filme", 30, true, TEXTO), voltar), 15);
        if (!aviso.isEmpty()) {
            inserir(tela, rotulo(aviso, 15, true, AZUL), 12);
        }
        JPanel ficha = cartao();
        JPanel resumo = coluna(PAINEL);
        inserir(resumo, textoLeitura(filme.getTitulo(), 25, true, true), 6);
        inserir(resumo, rotulo(metadados(filme), 15, false, SUAVE), 16);
        inserir(resumo, rotulo("Sinopse", 16, true, TEXTO), 5);
        inserir(resumo, textoLeitura(filme.getSinopse(), 16, false, true), 14);
        int quantidade = filme.getAnalises().size();
        String notas = quantidade == 0 ? media(filme)
                : media(filme) + " • " + quantidade + (quantidade == 1 ? " avaliação" : " avaliações");
        inserir(resumo, rotulo(notas, 17, true, AZUL), 0);
        JPanel fichaConteudo = new JPanel(new BorderLayout(22, 0));
        fichaConteudo.setOpaque(false);
        JPanel capaDetalhes = new JPanel(new BorderLayout());
        capaDetalhes.setOpaque(false);
        capaDetalhes.add(capa(145, 164), BorderLayout.NORTH);
        fichaConteudo.add(capaDetalhes, BorderLayout.WEST);
        fichaConteudo.add(resumo, BorderLayout.CENTER);
        inserir(ficha, fichaConteudo, 10);
        inserir(ficha, acoes(
                botao("Excluir filme", false, () -> excluirFilme(filme)),
                botao("Editar filme", false, () -> mostrarFormularioFilme(filme))), 0);
        inserir(tela, ficha, 20);
        JButton adicionar = botao("Adicionar análise", true, () -> mostrarAvaliacao(filme, null));
        inserir(tela, barra(rotulo("Análises", 23, true, TEXTO), adicionar), 12);
        if (quantidade == 0) {
            inserir(tela, rotulo("Este filme ainda não tem análises.", 15, false, SUAVE), 0);
        }
        for (Analise analise : filme.getAnalises()) {
            JPanel comentario = cartao();
            inserir(comentario, barra(rotulo("Análise #" + analise.getId(), 16, true, TEXTO),
                    rotulo(analise.getNota() + " / 10", 16, true, AZUL)), 8);
            inserir(comentario, textoLeitura(analise.getAnalise(), 15, false, true), 8);
            inserir(comentario, acoes(
                    botao("Excluir análise", false, () -> excluirAnalise(filme, analise)),
                    botao("Editar análise", false, () -> mostrarAvaliacao(filme, analise))), 0);
            inserir(tela, comentario, 10);
        }
        exibir(tela, voltar);
    }

    private void mostrarAvaliacao(Filme filme, Analise analise) {
        boolean editando = analise != null;
        JPanel tela = tela(false);
        Runnable voltar = () -> mostrarDetalhes(filme, "");
        inserir(tela, barra(rotulo(editando ? "Editar análise" : "Adicionar análise", 30, true, TEXTO),
                botao("‹ Voltar aos detalhes", false, voltar)), 12);
        inserir(tela, textoLeitura(filme.getTitulo(), 21, true, true), 8);
        inserir(tela, rotulo("Compartilhe sua opinião. Todos os campos são obrigatórios.",
                15, false, SUAVE), 18);
        JPanel formulario = cartao();
        limitarFormulario(formulario);
        JTextArea opiniao = areaTexto(6);
        campo(opiniao);
        CampoFormulario analiseCampo = adicionarCampo(formulario, "Sua análise *", 'O', opiniao, rolagem(opiniao));
        JLabel contador = rotulo("0 / 2.000 caracteres", 14, false, SUAVE);
        observar(opiniao, () -> {
            String texto = opiniao.getText().strip();
            int tamanho = texto.codePointCount(0, texto.length());
            contador.setText(tamanho + " / 2.000 caracteres");
            contador.setForeground(tamanho > Catalogo.LIMITE_ANALISE ? ERRO : SUAVE);
        });
        inserir(formulario, contador, 14);
        JComboBox<String> nota = new JComboBox<>();
        nota.addItem("Selecione uma nota");
        for (int valor = 0; valor <= 10; valor++) {
            nota.addItem(Integer.toString(valor));
        }
        if (editando) {
            opiniao.setText(analise.getAnalise());
            nota.setSelectedIndex(analise.getNota() + 1);
        }
        campo(nota);
        CampoFormulario notaCampo = adicionarCampo(formulario, "Nota (0 a 10) *", 'N', nota, nota);
        Map<Catalogo.Campo, CampoFormulario> campos = Map.of(
                Catalogo.Campo.ANALISE, analiseCampo, Catalogo.Campo.NOTA, notaCampo);
        JButton publicar = botao(editando ? "Salvar análise" : "Publicar análise", true, () -> {
            Integer valor = nota.getSelectedIndex() == 0 ? null : nota.getSelectedIndex() - 1;
            campos.values().forEach(CampoFormulario::limparErro);
            try {
                catalogo.salvarAnalise(filme, analise, opiniao.getText(), valor);
                mostrarDetalhes(filme, editando ? "Análise atualizada com sucesso." : "Análise publicada com sucesso.");
            } catch (Catalogo.Validacao ex) {
                campos.get(ex.campo()).mostrarErro(ex.getMessage());
            } catch (Catalogo.RegistroAusente ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
                mostrarDetalhes(filme, "");
            } catch (SQLException ex) {
                mostrarErroBanco(ex);
            }
        });
        inserir(formulario, acoes(botao("Cancelar", false, voltar), publicar), 0);
        inserir(tela, formulario, 0);
        exibir(tela, opiniao);
    }

    private void excluirFilme(Filme filme) {
        if (!confirmarExclusao("Excluir este filme e todas as suas análises?")) {
            return;
        }
        try {
            catalogo.excluirFilme(filme.getId());
            mostrarCatalogo("Filme excluído com sucesso.");
        } catch (Catalogo.RegistroAusente ex) {
            registroAusente(ex);
        } catch (SQLException ex) {
            mostrarErroBanco(ex);
        }
    }

    private void excluirAnalise(Filme filme, Analise analise) {
        if (!confirmarExclusao("Excluir esta análise?")) {
            return;
        }
        try {
            catalogo.excluirAnalise(filme, analise);
            mostrarDetalhes(filme, "Análise excluída com sucesso.");
        } catch (Catalogo.RegistroAusente ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            mostrarDetalhes(filme, "");
        } catch (SQLException ex) {
            mostrarErroBanco(ex);
        }
    }

    private boolean confirmarExclusao(String mensagem) {
        return JOptionPane.showConfirmDialog(this, mensagem, "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void registroAusente(Catalogo.RegistroAusente ex) {
        mostrarCatalogo(ex.getMessage());
    }

    private void mostrarErroBanco(SQLException ex) {
        LOG.log(Level.WARNING, "Falha no MySQL. SQLState: {0}; código: {1}",
                new Object[] {ex.getSQLState(), ex.getErrorCode()});
        JOptionPane.showMessageDialog(this,
                "A operação falhou. Confira a conexão, a configuração e os scripts do MySQL.",
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel tela(boolean cadastro) {
        destacar(menuCatalogo, !cadastro);
        destacar(menuCadastro, cadastro);
        JPanel painel = coluna(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        return painel;
    }

    private void exibir(JPanel painel, JComponent foco) {
        if (temporizadorBusca != null) {
            temporizadorBusca.stop();
        }
        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setBackground(FUNDO);
        conteudo.add(painel, BorderLayout.NORTH);
        JScrollPane scroll = rolagem(conteudo);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        area.removeAll();
        area.add(scroll, BorderLayout.CENTER);
        area.revalidate();
        area.repaint();
        SwingUtilities.invokeLater(foco::requestFocusInWindow);
    }

    private static String metadados(Filme filme) {
        return filme.getGenero() + " • " + filme.getAnoLancamento();
    }

    private static String media(Filme filme) {
        return filme.getAnalises().isEmpty()
                ? "Sem avaliações" : String.format(PT_BR, "%.1f / 10", filme.getMediaNotas());
    }

    private static JPanel coluna(Color cor) {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(cor);
        return painel;
    }

    private static JLabel capa(int largura, int altura) {
        JLabel capa = rotulo("FILME", 22, true, SUAVE);
        capa.setHorizontalAlignment(JLabel.CENTER);
        capa.setOpaque(true);
        capa.setBackground(FUNDO);
        capa.setPreferredSize(new Dimension(largura, altura));
        capa.setBorder(BorderFactory.createLineBorder(BORDA));
        return capa;
    }

    private static JPanel cartao() {
        JPanel painel = coluna(PAINEL);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        return painel;
    }

    private static void limitarFormulario(JPanel formulario) {
        formulario.setMaximumSize(new Dimension(LARGURA_FORMULARIO, Integer.MAX_VALUE));
    }

    private static JPanel barra(JComponent esquerda, JComponent direita) {
        JPanel painel = new JPanel(new BorderLayout(12, 0));
        painel.setOpaque(false);
        painel.add(esquerda, BorderLayout.CENTER);
        painel.add(direita, BorderLayout.EAST);
        return painel;
    }

    private static JPanel acoes(JButton cancelar, JButton confirmar) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        painel.setOpaque(false);
        painel.add(cancelar);
        painel.add(confirmar);
        return painel;
    }

    private static void inserir(JPanel painel, JComponent elemento, int espaco) {
        elemento.setAlignmentX(Component.LEFT_ALIGNMENT);
        painel.add(elemento);
        if (espaco > 0) {
            painel.add(Box.createVerticalStrut(espaco));
        }
    }

    private static JLabel rotulo(String valor, int tamanho, boolean negrito, Color cor) {
        JLabel rotulo = new JLabel(valor);
        rotulo.setForeground(cor);
        rotulo.setFont(fonte(tamanho, negrito));
        return rotulo;
    }

    private static Font fonte(int tamanho, boolean negrito) {
        return new Font(Font.SANS_SERIF, negrito ? Font.BOLD : Font.PLAIN, tamanho);
    }

    private static JButton botao(String texto, boolean principal, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.setFont(fonte(15, true));
        botao.setMargin(new Insets(9, 13, 9, 13));
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        destacar(botao, principal);
        contornoFoco(botao, new Insets(9, 13, 9, 13));
        botao.addActionListener(evento -> acao.run());
        botao.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "ativar");
        botao.getActionMap().put("ativar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                botao.doClick();
            }
        });
        return botao;
    }

    private static void destacar(JButton botao, boolean ativo) {
        botao.setBackground(ativo ? AZUL : PAINEL);
        botao.setForeground(ativo ? FUNDO : TEXTO);
    }

    private static JTextArea areaTexto(int linhas) {
        JTextArea texto = new JTextArea(linhas, 28);
        configurarAreaTexto(texto);
        return texto;
    }

    private static void configurarAreaTexto(JTextArea texto) {
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        KeyboardFocusManager teclado = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        for (int direcao : new int[] {KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS,
            KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS}) {
            texto.setFocusTraversalKeys(direcao, teclado.getDefaultFocusTraversalKeys(direcao));
        }
    }

    private static JTextArea textoLeitura(String valor, int tamanho, boolean negrito,
            boolean expandirAltura) {
        JTextArea texto = expandirAltura ? new TextoAjustavel() : new JTextArea();
        configurarAreaTexto(texto);
        texto.setFont(fonte(tamanho, negrito));
        texto.setForeground(TEXTO);
        texto.setOpaque(false);
        texto.setEditable(false);
        texto.setText(valor);
        return texto;
    }

    private static final class TextoAjustavel extends JTextArea {
        @Override
        public Dimension getPreferredSize() {
            Insets bordas = getInsets();
            int largura = getWidth() > 0 ? getWidth() : 360;
            View texto = getUI().getRootView(this);
            texto.setSize(Math.max(1, largura - bordas.left - bordas.right), Integer.MAX_VALUE);
            int altura = (int) Math.ceil(texto.getPreferredSpan(View.Y_AXIS));
            return new Dimension(largura, altura + bordas.top + bordas.bottom);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        public void setBounds(int x, int y, int largura, int altura) {
            int larguraAnterior = getWidth();
            super.setBounds(x, y, largura, altura);
            if (largura != larguraAnterior) {
                revalidate();
            }
        }
    }

    private static JScrollPane rolagem(Component conteudo) {
        JScrollPane scroll = new JScrollPane(conteudo);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(
                conteudo instanceof JTextArea texto && !texto.isEditable() ? PAINEL : FUNDO);
        return scroll;
    }

    private static void campo(JComponent componente) {
        componente.setFont(fonte(16, false));
        componente.setForeground(TEXTO);
        componente.setBackground(FUNDO);
        if (componente instanceof JComboBox<?> lista) {
            lista.setUI(new BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    return new BasicArrowButton(BasicArrowButton.SOUTH, PAINEL, PAINEL, SUAVE, PAINEL);
                }
            });
        }
        contornoFoco(componente, new Insets(7, 9, 7, 9));
        if (componente instanceof JTextComponent texto) {
            texto.setCaretColor(TEXTO);
        }
    }

    private static void contornoFoco(JComponent componente, Insets margem) {
        var comum = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(margem.top, margem.left, margem.bottom, margem.right));
        var foco = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TEXTO, 2),
                BorderFactory.createEmptyBorder(margem.top - 1, margem.left - 1,
                        margem.bottom - 1, margem.right - 1));
        componente.setBorder(comum);
        componente.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evento) {
                componente.setBorder(foco);
            }

            @Override
            public void focusLost(FocusEvent evento) {
                componente.setBorder(comum);
            }
        });
    }

    private static CampoFormulario adicionarCampo(JPanel painel, String nome, char tecla,
            JComponent campo, JComponent exibicao) {
        JLabel legenda = rotulo(nome, 15, true, TEXTO);
        legenda.setLabelFor(campo);
        legenda.setDisplayedMnemonic(tecla);
        inserir(painel, legenda, 5);
        exibicao.setMaximumSize(new Dimension(Integer.MAX_VALUE, exibicao.getPreferredSize().height));
        inserir(painel, exibicao, 4);
        JLabel erro = rotulo("", 14, true, ERRO);
        erro.setVisible(false);
        inserir(painel, erro, 8);
        return new CampoFormulario(campo, erro);
    }

    private record CampoFormulario(JComponent componente, JLabel erro) {
        void mostrarErro(String mensagem) {
            erro.setText(mensagem);
            erro.setVisible(true);
            componente.getAccessibleContext().setAccessibleDescription(mensagem);
            componente.scrollRectToVisible(new Rectangle(componente.getSize()));
            componente.requestFocusInWindow();
        }

        void limparErro() {
            erro.setText("");
            erro.setVisible(false);
            componente.getAccessibleContext().setAccessibleDescription(null);
        }
    }

    private static void observar(JTextComponent campo, Runnable atualizar) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                atualizar.run();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                atualizar.run();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
                atualizar.run();
            }
        });
    }
}
