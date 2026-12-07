# CinemaCultural

**Status do projeto:** Em desenvolvimento

## Objetivo

Organizar um catálogo de filmes em uma aplicação desktop e reunir os comentários e as notas de cada obra. Projeto Integrador do Senac.

## Time de desenvolvedores

Identificação de exibição pendente de confirmação.

## Tecnologias

Java 17 e Swing para a interface desktop, MySQL para o banco de dados e JDBC com MySQL Connector/J para a persistência. O projeto usa Maven e pode ser aberto no Apache NetBeans.

## Funcionalidades

- Cadastrar filmes com título, sinopse, ano de lançamento e gênero.
- Consultar o catálogo, buscar por título ou gênero e abrir os detalhes de um filme.
- Registrar análises com comentário e nota de 0 a 10, editar e excluir análises.
- Excluir um filme e suas análises mediante confirmação.

## Como executar

1. Com o MySQL em execução, rode `sql/01_schema.sql` e depois `sql/02_dados_iniciais.sql`. Execute o segundo script uma vez no banco recém-criado para carregar gêneros, filmes e análises de exemplo.
2. Copie `db.properties.example` para `db.properties` na raiz do projeto. Ajuste a URL, o usuário e a senha de uma conta com acesso ao banco `cinemacultural`. O Git ignora essa cópia local.
3. No NetBeans, abra a pasta que contém `pom.xml`, selecione o JDK 17 e execute o projeto. A ação de execução do NetBeans compila a aplicação e abre a interface do catálogo.
