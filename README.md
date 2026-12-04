# Sistema de Delivery (CRUD em Java com MySQL)

Projeto de Programação Orientada a Objetos. É uma aplicação de console para gerenciar **clientes** e **pedidos** de um delivery, com banco de dados MySQL e consulta de endereço pela API pública **ViaCEP**.

## Funcionalidades

- CRUD completo de **Cliente** (cadastrar, listar, atualizar, excluir)
- CRUD completo de **Pedido** (cadastrar, listar todos, listar por cliente, atualizar, excluir)
- Relacionamento: cada pedido pertence a um cliente (chave estrangeira)
- Endereço do cliente preenchido automaticamente a partir do CEP (API ViaCEP)
- Validação dos dados (campos obrigatórios, e-mail, telefone, CEP, valor) e tratamento de erros
- Backup dos pedidos em arquivo, com serialização de objetos

## Tecnologias e dependências

| Item | Versão |
|---|---|
| Java (JDK) | 17 ou superior |
| Maven | 3.8 ou superior |
| MySQL Server | 8.0 |
| mysql-connector-j | 9.1.0 |
| dotenv-java | 3.0.0 |
| Gson | 2.11.0 |

As bibliotecas (mysql-connector-j, dotenv-java e Gson) são baixadas automaticamente pelo Maven, a partir do `pom.xml`.

## Como instalar e executar

### 1. Pré-requisitos

- **JDK 17 ou superior:** https://adoptium.net
- **Maven:** https://maven.apache.org/download.cgi
- **MySQL 8.0:** https://dev.mysql.com/downloads/installer
- **Git:** https://git-scm.com
- Conexão com a internet (necessária para baixar as dependências e para consultar o CEP)

Confira a instalação no terminal:

```
java -version
mvn -v
```

### 2. Baixar o projeto

```
git clone https://github.com/yuritorress/projeto-poo-m0034.git
cd projeto-poo-m0034
```

### 3. Preparar o banco de dados

Com o MySQL rodando, execute o script que cria o banco `delivery` e o usuário do projeto. Escolha uma das formas:

**Pelo terminal** (vai pedir a senha do usuário root do MySQL):

```
mysql -u root -p < database/setup.sql
```

**Pelo MySQL Workbench:** abra o arquivo `database/setup.sql`, e execute tudo (ícone do raio).

As tabelas `cliente` e `pedido` são criadas automaticamente pelo programa na primeira execução (arquivo `src/main/resources/schema.sql`).

### 4. Configurar o arquivo `.env`

Copie o arquivo de exemplo:

```
copy .env.example .env
```

(No Linux ou Mac: `cp .env.example .env`)

O `.env.example` já vem com os valores corretos para o usuário criado no passo anterior:

```
DB_HOST=localhost
DB_PORT=3306
DB_NAME=delivery
DB_USER=delivery_user
DB_PASSWORD=

> **Atenção:** o `DB_USER` e o `DB_PASSWORD` do `.env` precisam ser de um usuário que exista no **seu** MySQL. O script `database/setup.sql` cria o usuário `delivery_user`; se você pulou esse passo, ou prefere usar outro usuário (por exemplo, `root`), edite essas duas linhas do `.env` com os dados do seu MySQL. Se o usuário ou a senha estiverem errados, o programa mostra `Access denied for user` e não conecta. Ao usar outro usuário, o banco `delivery` precisa existir (`CREATE DATABASE delivery;`).
```

Se o MySQL estiver em outra porta ou usar outro usuário, altere os valores no `.env`.

### 5. Executar

```
mvn compile exec:java
```

O menu principal será exibido no terminal.

## Como usar

O sistema é controlado digitando o número da opção desejada:

1. **Clientes:** cadastrar, listar, atualizar e excluir. Ao informar o CEP, o endereço é preenchido sozinho.
2. **Pedidos:** cadastrar, listar, listar por cliente, atualizar e excluir.
3. **Backup de pedidos:** exportar os pedidos para o arquivo `backup_pedidos.ser` e ler o backup.
0. **Sair**

Observação: um cliente que possui pedidos não pode ser excluído. Exclua os pedidos primeiro.

## Estrutura do projeto

```
src/main/java/br/edu/poo/m0034/
├── Main.java            # menu interativo
├── model/               # Entidade (abstrata), Cliente, Pedido
├── dao/                 # Crud (interface), ClienteDAO, PedidoDAO
├── service/             # ClienteService, PedidoService (regras e validações)
├── api/                 # ViaCepClient, Endereco, ConsultaCepTask (Thread)
└── util/                # Conexao (Singleton), Entrada, BackupPedidos, ValidacaoException
src/main/resources/schema.sql   # criação das tabelas
database/setup.sql              # criação do banco e do usuário
```

## Conteúdos das aulas

Variáveis, `final` e String; classes e objetos; construtores e atributos privados; retorno de função; laços e condicionais; herança; classe abstrata, interface e polimorfismo; arrays; tratamento de exceções (inclusive exceção própria); entrada de dados com `Scanner`; serialização; threads; padrões de projeto (Singleton e DAO).

## Solução de problemas

| Mensagem | Causa e solução |
|---|---|
| `Access denied for user` | Usuário ou senha do `.env` não existem no seu MySQL. Execute `database/setup.sql` ou ajuste `DB_USER` e `DB_PASSWORD` no `.env`. |
| `Communications link failure` | O MySQL não está rodando. Inicie o serviço MySQL80. |
| `Não foi possível consultar o CEP` | Sem internet ou firewall bloqueando. O cadastro de cliente depende da API. |
| `release version 17 not supported` | JDK mais antigo que o 17. Instale o JDK 17 ou superior. |

## Autor

Yuri Torres Fernandes

Projeto Acadêmico – Disciplina de Programação Orientada a Objetos
